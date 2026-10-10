package com.artexhibition.dto;

import com.artexhibition.model.Artwork;
import com.artexhibition.model.ArtworkStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ArtworkDto {

    public static class CreateRequest {
        @NotBlank(message = "Artwork title is required")
        private String title;

        private String description;

        @NotBlank(message = "Image URL is required")
        private String imageUrl;

        private String thumbnailUrl;
        private Long categoryId;
        private String medium;
        private String dimensions;
        private Integer yearCreated;

        @NotNull(message = "Original price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than zero")
        private BigDecimal originalPrice;

        private BigDecimal discountPercent = BigDecimal.ZERO;
        private boolean forSale = true;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public String getThumbnailUrl() { return thumbnailUrl; }
        public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public String getMedium() { return medium; }
        public void setMedium(String medium) { this.medium = medium; }
        public String getDimensions() { return dimensions; }
        public void setDimensions(String dimensions) { this.dimensions = dimensions; }
        public Integer getYearCreated() { return yearCreated; }
        public void setYearCreated(Integer yearCreated) { this.yearCreated = yearCreated; }
        public BigDecimal getOriginalPrice() { return originalPrice; }
        public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
        public BigDecimal getDiscountPercent() { return discountPercent; }
        public void setDiscountPercent(BigDecimal discountPercent) { this.discountPercent = discountPercent; }
        public boolean isForSale() { return forSale; }
        public void setForSale(boolean forSale) { this.forSale = forSale; }
    }

    public static class UpdateRequest {
        private String title;
        private String description;
        private String imageUrl;
        private String thumbnailUrl;
        private Long categoryId;
        private String medium;
        private String dimensions;
        private Integer yearCreated;
        private BigDecimal originalPrice;
        private BigDecimal discountPercent;
        private Boolean forSale;
        private ArtworkStatus status;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public String getThumbnailUrl() { return thumbnailUrl; }
        public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public String getMedium() { return medium; }
        public void setMedium(String medium) { this.medium = medium; }
        public String getDimensions() { return dimensions; }
        public void setDimensions(String dimensions) { this.dimensions = dimensions; }
        public Integer getYearCreated() { return yearCreated; }
        public void setYearCreated(Integer yearCreated) { this.yearCreated = yearCreated; }
        public BigDecimal getOriginalPrice() { return originalPrice; }
        public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
        public BigDecimal getDiscountPercent() { return discountPercent; }
        public void setDiscountPercent(BigDecimal discountPercent) { this.discountPercent = discountPercent; }
        public Boolean getForSale() { return forSale; }
        public void setForSale(Boolean forSale) { this.forSale = forSale; }
        public ArtworkStatus getStatus() { return status; }
        public void setStatus(ArtworkStatus status) { this.status = status; }
    }

    public static class ModerationRequest {
        @NotNull(message = "Status is required (APPROVED or REJECTED)")
        private ArtworkStatus status;
        private String comment;

        public ArtworkStatus getStatus() { return status; }
        public void setStatus(ArtworkStatus status) { this.status = status; }
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
    }
}
