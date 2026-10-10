package com.artexhibition.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AuctionDto {

    public static class CreateRequest {
        @NotBlank(message = "Title is required")
        private String title;
        private String description;
        @NotNull(message = "Artwork ID is required")
        private Long artworkId;
        @NotNull(message = "Starting price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Starting price must be greater than zero")
        private BigDecimal startingPrice;
        private BigDecimal reservePrice;
        private BigDecimal minBidIncrement = BigDecimal.valueOf(25.00);
        @NotNull(message = "Start time is required")
        private LocalDateTime startTime;
        @NotNull(message = "End time is required")
        private LocalDateTime endTime;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Long getArtworkId() { return artworkId; }
        public void setArtworkId(Long artworkId) { this.artworkId = artworkId; }
        public BigDecimal getStartingPrice() { return startingPrice; }
        public void setStartingPrice(BigDecimal startingPrice) { this.startingPrice = startingPrice; }
        public BigDecimal getReservePrice() { return reservePrice; }
        public void setReservePrice(BigDecimal reservePrice) { this.reservePrice = reservePrice; }
        public BigDecimal getMinBidIncrement() { return minBidIncrement; }
        public void setMinBidIncrement(BigDecimal minBidIncrement) { this.minBidIncrement = minBidIncrement; }
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    }

    public static class BidRequest {
        @NotNull(message = "Bid amount is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Bid amount must be greater than zero")
        private BigDecimal amount;

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }
}
