package com.artexhibition.repository;

import com.artexhibition.model.Artwork;
import com.artexhibition.model.Conversation;
import com.artexhibition.model.NegotiationOffer;
import com.artexhibition.model.OfferStatus;
import com.artexhibition.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NegotiationOfferRepository extends JpaRepository<NegotiationOffer, Long> {
    List<NegotiationOffer> findByConversationOrderByCreatedAtDesc(Conversation conversation);
    List<NegotiationOffer> findByOfferedByOrderByCreatedAtDesc(User offeredBy);
    List<NegotiationOffer> findByOfferedToOrderByCreatedAtDesc(User offeredTo);
    Optional<NegotiationOffer> findByArtworkAndOfferedByAndStatus(Artwork artwork, User offeredBy, OfferStatus status);
}
