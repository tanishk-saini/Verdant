package com.artexhibition.controller;

import com.artexhibition.dto.ApiResponse;
import com.artexhibition.dto.MessageDto;
import com.artexhibition.model.Conversation;
import com.artexhibition.model.Message;
import com.artexhibition.model.NegotiationOffer;
import com.artexhibition.model.User;
import com.artexhibition.security.SecurityUtils;
import com.artexhibition.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/conversations")
    public ResponseEntity<ApiResponse<List<Conversation>>> getUserConversations() {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(messageService.getUserConversations(currentUser)));
    }

    @PostMapping("/conversations")
    public ResponseEntity<ApiResponse<Conversation>> startConversation(
            @Valid @RequestBody MessageDto.StartConversationRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        Conversation conversation = messageService.startConversation(currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Conversation started", conversation));
    }

    @GetMapping("/conversations/{id}")
    public ResponseEntity<ApiResponse<Conversation>> getConversationDetails(@PathVariable Long id) {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(messageService.getConversationById(id, currentUser)));
    }

    @GetMapping("/conversations/{id}/messages")
    public ResponseEntity<ApiResponse<List<Message>>> getConversationMessages(@PathVariable Long id) {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(messageService.getConversationMessages(id, currentUser)));
    }

    @PostMapping("/conversations/{id}")
    public ResponseEntity<ApiResponse<Message>> sendMessage(
            @PathVariable Long id,
            @Valid @RequestBody MessageDto.SendMessageRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        Message message = messageService.sendMessage(id, currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Message sent", message));
    }

    @PostMapping("/offer")
    public ResponseEntity<ApiResponse<NegotiationOffer>> makeOffer(
            @Valid @RequestBody MessageDto.CreateOfferRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        NegotiationOffer offer = messageService.makeOffer(currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Offer submitted to artist/owner", offer));
    }

    @PostMapping("/offer/{id}/respond")
    public ResponseEntity<ApiResponse<NegotiationOffer>> respondToOffer(
            @PathVariable Long id,
            @Valid @RequestBody MessageDto.RespondOfferRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        NegotiationOffer offer = messageService.respondToOffer(id, currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Offer response recorded: " + request.getAction(), offer));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount() {
        User currentUser = SecurityUtils.getCurrentUserOrNull();
        long count = currentUser != null ? messageService.getUnreadMessagesCount(currentUser) : 0;
        Map<String, Long> res = new HashMap<>();
        res.put("unreadCount", count);
        return ResponseEntity.ok(ApiResponse.ok(res));
    }
}
