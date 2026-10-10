package com.artexhibition.service;

import com.artexhibition.dto.MessageDto;
import com.artexhibition.exception.BadRequestException;
import com.artexhibition.exception.ForbiddenException;
import com.artexhibition.exception.ResourceNotFoundException;
import com.artexhibition.model.*;
import com.artexhibition.repository.ArtworkRepository;
import com.artexhibition.repository.ConversationRepository;
import com.artexhibition.repository.MessageRepository;
import com.artexhibition.repository.NegotiationOfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final NegotiationOfferRepository negotiationOfferRepository;
    private final ArtworkRepository artworkRepository;
    private final UserService userService;

    public MessageService(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            NegotiationOfferRepository negotiationOfferRepository,
            ArtworkRepository artworkRepository,
            UserService userService
    ) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.negotiationOfferRepository = negotiationOfferRepository;
        this.artworkRepository = artworkRepository;
        this.userService = userService;
    }

    @Transactional
    public Conversation startConversation(User initiator, MessageDto.StartConversationRequest request) {
        if (initiator.getId().equals(request.getRecipientId())) {
            throw new BadRequestException("You cannot start a conversation with yourself.");
        }

        User recipient = userService.getUserById(request.getRecipientId());
        Artwork artwork = null;
        if (request.getArtworkId() != null) {
            artwork = artworkRepository.findById(request.getArtworkId()).orElse(null);
        }

        // Check if existing conversation exists
        List<Conversation> existing = conversationRepository.findByParticipantsAndArtwork(initiator, recipient, artwork);
        Conversation conversation;
        if (!existing.isEmpty()) {
            conversation = existing.get(0);
            conversation.setLastMessageAt(LocalDateTime.now());
        } else {
            conversation = new Conversation(artwork, initiator, recipient);
            conversation = conversationRepository.save(conversation);
        }

        Message message = new Message(conversation, initiator, request.getMessage().trim());
        messageRepository.save(message);

        return conversation;
    }

    @Transactional
    public Message sendMessage(Long conversationId, User sender, MessageDto.SendMessageRequest request) {
        Conversation conversation = getConversationById(conversationId, sender);

        Message message = new Message(conversation, sender, request.getContent().trim());
        Message savedMessage = messageRepository.save(message);

        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return savedMessage;
    }

    @Transactional
    public NegotiationOffer makeOffer(User buyer, MessageDto.CreateOfferRequest request) {
        Conversation conversation = getConversationById(request.getConversationId(), buyer);
        Artwork artwork = artworkRepository.findById(request.getArtworkId())
                .orElseThrow(() -> new ResourceNotFoundException("Artwork not found with id: " + request.getArtworkId()));

        User owner = artwork.getCurrentOwner();
        if (owner.getId().equals(buyer.getId())) {
            throw new BadRequestException("You cannot make an offer on your own artwork.");
        }

        if (artwork.getStatus() != ArtworkStatus.APPROVED || !artwork.isForSale()) {
            throw new BadRequestException("Artwork is not currently available for price negotiation.");
        }

        NegotiationOffer offer = new NegotiationOffer();
        offer.setConversation(conversation);
        offer.setArtwork(artwork);
        offer.setOfferedBy(buyer);
        offer.setOfferedTo(owner);
        offer.setOfferAmount(request.getOfferAmount());
        offer.setStatus(OfferStatus.PENDING);
        offer.setNote(request.getNote());
        offer.setCreatedAt(LocalDateTime.now());

        NegotiationOffer savedOffer = negotiationOfferRepository.save(offer);

        // Append offer message into the conversation thread
        String offerContent = "[Price Offer] Offered $" + request.getOfferAmount() + " for \"" + artwork.getTitle() + "\"." +
                (request.getNote() != null && !request.getNote().isBlank() ? " Note: " + request.getNote() : "");
        Message msg = new Message(conversation, buyer, offerContent);
        msg.setOffer(savedOffer);
        messageRepository.save(msg);

        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return savedOffer;
    }

    @Transactional
    public NegotiationOffer respondToOffer(Long offerId, User currentUser, MessageDto.RespondOfferRequest request) {
        NegotiationOffer offer = negotiationOfferRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found with id: " + offerId));

        if (!offer.getOfferedTo().getId().equals(currentUser.getId()) && currentUser.getRole() != Role.ROLE_ADMIN) {
            throw new ForbiddenException("Only the artwork owner can accept or reject this offer.");
        }

        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new BadRequestException("Offer has already been responded to (Current status: " + offer.getStatus() + ").");
        }

        offer.setStatus(request.getAction());
        offer.setRespondedAt(LocalDateTime.now());
        NegotiationOffer savedOffer = negotiationOfferRepository.save(offer);

        // Append response message
        String responseContent = "[Offer " + request.getAction() + "] The offer of $" + offer.getOfferAmount() +
                " for \"" + offer.getArtwork().getTitle() + "\" was " + request.getAction().name().toLowerCase() + ".";
        Message msg = new Message(offer.getConversation(), currentUser, responseContent);
        msg.setOffer(savedOffer);
        messageRepository.save(msg);

        offer.getConversation().setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(offer.getConversation());

        return savedOffer;
    }

    public Conversation getConversationById(Long id, User currentUser) {
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found with id: " + id));

        boolean isUser1 = conversation.getUser1().getId().equals(currentUser.getId());
        boolean isUser2 = conversation.getUser2().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ROLE_ADMIN;

        if (!isUser1 && !isUser2 && !isAdmin) {
            throw new ForbiddenException("You do not have access to this conversation.");
        }

        return conversation;
    }

    public List<Conversation> getUserConversations(User user) {
        return conversationRepository.findUserConversations(user);
    }

    @Transactional
    public List<Message> getConversationMessages(Long conversationId, User currentUser) {
        Conversation conversation = getConversationById(conversationId, currentUser);
        List<Message> messages = messageRepository.findByConversationOrderBySentAtAsc(conversation);

        // Mark incoming unread messages as read
        for (Message m : messages) {
            if (!m.getSender().getId().equals(currentUser.getId()) && !m.isReadStatus()) {
                m.setReadStatus(true);
                messageRepository.save(m);
            }
        }

        return messages;
    }

    public long getUnreadMessagesCount(User user) {
        return messageRepository.countUnreadMessagesForUser(user);
    }
}
