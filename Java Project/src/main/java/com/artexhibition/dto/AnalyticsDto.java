package com.artexhibition.dto;

import java.math.BigDecimal;

public class AnalyticsDto {

    public static class AdminStats {
        private long totalUsers;
        private long totalArtists;
        private long totalCollectors;
        private long totalArtworks;
        private long pendingArtworks;
        private long approvedArtworks;
        private long totalExhibitions;
        private long activeExhibitions;
        private long activeAuctions;
        private long totalPurchases;
        private BigDecimal totalSalesVolume;
        private BigDecimal totalPlatformFees;

        public AdminStats() {}

        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        public long getTotalArtists() { return totalArtists; }
        public void setTotalArtists(long totalArtists) { this.totalArtists = totalArtists; }
        public long getTotalCollectors() { return totalCollectors; }
        public void setTotalCollectors(long totalCollectors) { this.totalCollectors = totalCollectors; }
        public long getTotalArtworks() { return totalArtworks; }
        public void setTotalArtworks(long totalArtworks) { this.totalArtworks = totalArtworks; }
        public long getPendingArtworks() { return pendingArtworks; }
        public void setPendingArtworks(long pendingArtworks) { this.pendingArtworks = pendingArtworks; }
        public long getApprovedArtworks() { return approvedArtworks; }
        public void setApprovedArtworks(long approvedArtworks) { this.approvedArtworks = approvedArtworks; }
        public long getTotalExhibitions() { return totalExhibitions; }
        public void setTotalExhibitions(long totalExhibitions) { this.totalExhibitions = totalExhibitions; }
        public long getActiveExhibitions() { return activeExhibitions; }
        public void setActiveExhibitions(long activeExhibitions) { this.activeExhibitions = activeExhibitions; }
        public long getActiveAuctions() { return activeAuctions; }
        public void setActiveAuctions(long activeAuctions) { this.activeAuctions = activeAuctions; }
        public long getTotalPurchases() { return totalPurchases; }
        public void setTotalPurchases(long totalPurchases) { this.totalPurchases = totalPurchases; }
        public BigDecimal getTotalSalesVolume() { return totalSalesVolume; }
        public void setTotalSalesVolume(BigDecimal totalSalesVolume) { this.totalSalesVolume = totalSalesVolume; }
        public BigDecimal getTotalPlatformFees() { return totalPlatformFees; }
        public void setTotalPlatformFees(BigDecimal totalPlatformFees) { this.totalPlatformFees = totalPlatformFees; }
    }

    public static class ArtistStats {
        private long totalArtworks;
        private long approvedArtworks;
        private long pendingArtworks;
        private long soldArtworks;
        private long exhibitionCount;
        private BigDecimal totalEarnings;
        private long activeAuctions;
        private long unreadMessages;

        public ArtistStats() {}

        public long getTotalArtworks() { return totalArtworks; }
        public void setTotalArtworks(long totalArtworks) { this.totalArtworks = totalArtworks; }
        public long getApprovedArtworks() { return approvedArtworks; }
        public void setApprovedArtworks(long approvedArtworks) { this.approvedArtworks = approvedArtworks; }
        public long getPendingArtworks() { return pendingArtworks; }
        public void setPendingArtworks(long pendingArtworks) { this.pendingArtworks = pendingArtworks; }
        public long getSoldArtworks() { return soldArtworks; }
        public void setSoldArtworks(long soldArtworks) { this.soldArtworks = soldArtworks; }
        public long getExhibitionCount() { return exhibitionCount; }
        public void setExhibitionCount(long exhibitionCount) { this.exhibitionCount = exhibitionCount; }
        public BigDecimal getTotalEarnings() { return totalEarnings; }
        public void setTotalEarnings(BigDecimal totalEarnings) { this.totalEarnings = totalEarnings; }
        public long getActiveAuctions() { return activeAuctions; }
        public void setActiveAuctions(long activeAuctions) { this.activeAuctions = activeAuctions; }
        public long getUnreadMessages() { return unreadMessages; }
        public void setUnreadMessages(long unreadMessages) { this.unreadMessages = unreadMessages; }
    }

    public static class CollectorStats {
        private long collectionCount;
        private long wishlistCount;
        private long totalPurchases;
        private BigDecimal totalSpent;
        private long activeBidsCount;
        private long unreadMessages;

        public CollectorStats() {}

        public long getCollectionCount() { return collectionCount; }
        public void setCollectionCount(long collectionCount) { this.collectionCount = collectionCount; }
        public long getWishlistCount() { return wishlistCount; }
        public void setWishlistCount(long wishlistCount) { this.wishlistCount = wishlistCount; }
        public long getTotalPurchases() { return totalPurchases; }
        public void setTotalPurchases(long totalPurchases) { this.totalPurchases = totalPurchases; }
        public BigDecimal getTotalSpent() { return totalSpent; }
        public void setTotalSpent(BigDecimal totalSpent) { this.totalSpent = totalSpent; }
        public long getActiveBidsCount() { return activeBidsCount; }
        public void setActiveBidsCount(long activeBidsCount) { this.activeBidsCount = activeBidsCount; }
        public long getUnreadMessages() { return unreadMessages; }
        public void setUnreadMessages(long unreadMessages) { this.unreadMessages = unreadMessages; }
    }
}
