package com.artexhibition.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PurchaseDto {

    public static class DirectCheckoutRequest {
        @NotNull(message = "Artwork ID is required")
        private Long artworkId;

        @NotBlank(message = "Billing name is required")
        private String billingName;

        @NotBlank(message = "Billing email is required")
        private String billingEmail;

        private String paymentMethod; // e.g. "SIMULATED_CARD"
        private String cardNumberLast4;

        public Long getArtworkId() { return artworkId; }
        public void setArtworkId(Long artworkId) { this.artworkId = artworkId; }
        public String getBillingName() { return billingName; }
        public void setBillingName(String billingName) { this.billingName = billingName; }
        public String getBillingEmail() { return billingEmail; }
        public void setBillingEmail(String billingEmail) { this.billingEmail = billingEmail; }
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
        public String getCardNumberLast4() { return cardNumberLast4; }
        public void setCardNumberLast4(String cardNumberLast4) { this.cardNumberLast4 = cardNumberLast4; }
    }

    public static class NegotiatedCheckoutRequest {
        @NotNull(message = "Offer ID is required")
        private Long offerId;

        @NotBlank(message = "Billing name is required")
        private String billingName;

        @NotBlank(message = "Billing email is required")
        private String billingEmail;

        private String paymentMethod;
        private String cardNumberLast4;

        public Long getOfferId() { return offerId; }
        public void setOfferId(Long offerId) { this.offerId = offerId; }
        public String getBillingName() { return billingName; }
        public void setBillingName(String billingName) { this.billingName = billingName; }
        public String getBillingEmail() { return billingEmail; }
        public void setBillingEmail(String billingEmail) { this.billingEmail = billingEmail; }
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
        public String getCardNumberLast4() { return cardNumberLast4; }
        public void setCardNumberLast4(String cardNumberLast4) { this.cardNumberLast4 = cardNumberLast4; }
    }
}
