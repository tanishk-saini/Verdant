package com.artexhibition.dto;

import com.artexhibition.model.OfferStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class MessageDto {

    public static class StartConversationRequest {
        private Long artworkId;
        @NotNull(message = "Recipient user ID is required")
        private Long recipientId;
        @NotBlank(message = "Message content is required")
        private String message;

        public Long getArtworkId() { return artworkId; }
        public void setArtworkId(Long artworkId) { this.artworkId = artworkId; }
        public Long getRecipientId() { return recipientId; }
        public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    public static class SendMessageRequest {
        @NotBlank(message = "Message content cannot be blank")
        private String content;

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }

    public static class CreateOfferRequest {
        @NotNull(message = "Conversation ID is required")
        private Long conversationId;
        @NotNull(message = "Artwork ID is required")
        private Long artworkId;
        @NotNull(message = "Offer amount is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Offer amount must be greater than zero")
        private BigDecimal offerAmount;
        private String note;

        public Long getConversationId() { return conversationId; }
        public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
        public Long getArtworkId() { return artworkId; }
        public void setArtworkId(Long artworkId) { this.artworkId = artworkId; }
        public BigDecimal getOfferAmount() { return offerAmount; }
        public void setOfferAmount(BigDecimal offerAmount) { this.offerAmount = offerAmount; }
        public String getNote() { return note; }
        public void setNote(String note) { this.note = note; }
    }

    public static class RespondOfferRequest {
        @NotNull(message = "Action is required (ACCEPTED or REJECTED)")
        private OfferStatus action; // ACCEPTED or REJECTED

        public OfferStatus getAction() { return action; }
        public void setAction(OfferStatus action) { this.action = action; }
    }
}
