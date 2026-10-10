package com.artexhibition.repository;

import com.artexhibition.model.Auction;
import com.artexhibition.model.Bid;
import com.artexhibition.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByAuctionOrderByBidTimeDesc(Auction auction);
    List<Bid> findByBidderOrderByBidTimeDesc(User bidder);
    Optional<Bid> findTopByAuctionOrderByAmountDesc(Auction auction);
    long countByAuction(Auction auction);
}
