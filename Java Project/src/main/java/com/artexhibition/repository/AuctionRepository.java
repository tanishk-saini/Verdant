package com.artexhibition.repository;

import com.artexhibition.model.Auction;
import com.artexhibition.model.AuctionStatus;
import com.artexhibition.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuctionRepository extends JpaRepository<Auction, Long> {
    List<Auction> findByStatusOrderByEndTimeAsc(AuctionStatus status);
    List<Auction> findBySellerOrderByCreatedAtDesc(User seller);
    long countByStatus(AuctionStatus status);

    @Query("SELECT a FROM Auction a WHERE " +
           "(:status IS NULL OR a.status = :status) AND " +
           "(:query IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(a.artwork.title) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Auction> searchAuctions(@Param("query") String query, @Param("status") AuctionStatus status, Pageable pageable);

    @Query("SELECT a FROM Auction a WHERE a.status = 'ACTIVE' AND a.endTime <= :now AND a.settled = false")
    List<Auction> findAuctionsDueForClosure(@Param("now") LocalDateTime now);

    @Query("SELECT a FROM Auction a WHERE a.status = 'SCHEDULED' AND a.startTime <= :now")
    List<Auction> findAuctionsDueToStart(@Param("now") LocalDateTime now);

    @Query("SELECT DISTINCT a FROM Auction a JOIN Bid b ON b.auction = a WHERE b.bidder = :bidder ORDER BY a.endTime DESC")
    List<Auction> findAuctionsParticipatedBy(@Param("bidder") User bidder);
}
