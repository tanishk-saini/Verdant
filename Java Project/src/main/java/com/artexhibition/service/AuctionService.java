package com.artexhibition.service;

import com.artexhibition.dto.AuctionDto;
import com.artexhibition.exception.BadRequestException;
import com.artexhibition.exception.ForbiddenException;
import com.artexhibition.exception.ResourceNotFoundException;
import com.artexhibition.model.*;
import com.artexhibition.repository.ArtworkRepository;
import com.artexhibition.repository.AuctionRepository;
import com.artexhibition.repository.BidRepository;
import com.artexhibition.repository.PurchaseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AuctionService {

    private final AuctionRepository auctionRepository;
    private final BidRepository bidRepository;
    private final ArtworkRepository artworkRepository;
    private final PurchaseRepository purchaseRepository;

    @Value("${app.platform-fee-percent:10.0}")
    private double platformFeePercent;

    public AuctionService(
            AuctionRepository auctionRepository,
            BidRepository bidRepository,
            ArtworkRepository artworkRepository,
            PurchaseRepository purchaseRepository
    ) {
        this.auctionRepository = auctionRepository;
        this.bidRepository = bidRepository;
        this.artworkRepository = artworkRepository;
        this.purchaseRepository = purchaseRepository;
    }

    @Transactional
    public Auction createAuction(User seller, AuctionDto.CreateRequest request) {
        Artwork artwork = artworkRepository.findById(request.getArtworkId())
                .orElseThrow(() -> new ResourceNotFoundException("Artwork not found with id: " + request.getArtworkId()));

        if (!artwork.getCurrentOwner().getId().equals(seller.getId()) && seller.getRole() != Role.ROLE_ADMIN) {
            throw new ForbiddenException("You can only create auctions for artworks you currently own.");
        }

        if (artwork.getStatus() == ArtworkStatus.SOLD) {
            throw new BadRequestException("Sold artworks cannot be listed on auction.");
        }
        if (artwork.getStatus() == ArtworkStatus.AUCTION_LISTED) {
            throw new BadRequestException("This artwork is already listed in another auction.");
        }
        if (artwork.getStatus() != ArtworkStatus.APPROVED && seller.getRole() != Role.ROLE_ADMIN) {
            throw new BadRequestException("Artwork must be approved before being listed on auction.");
        }

        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new BadRequestException("Auction end time must be after start time.");
        }

        Auction auction = new Auction();
        auction.setTitle(request.getTitle().trim());
        auction.setDescription(request.getDescription());
        auction.setArtwork(artwork);
        auction.setSeller(seller);
        auction.setStartingPrice(request.getStartingPrice());
        auction.setReservePrice(request.getReservePrice());
        if (request.getMinBidIncrement() != null && request.getMinBidIncrement().compareTo(BigDecimal.ZERO) > 0) {
            auction.setMinBidIncrement(request.getMinBidIncrement());
        } else {
            auction.setMinBidIncrement(BigDecimal.valueOf(25.00));
        }
        auction.setStartTime(request.getStartTime());
        auction.setEndTime(request.getEndTime());
        auction.setBidCount(0);
        auction.setSettled(false);
        auction.setCreatedAt(LocalDateTime.now());

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(request.getStartTime())) {
            auction.setStatus(AuctionStatus.SCHEDULED);
        } else if (now.isAfter(request.getEndTime())) {
            auction.setStatus(AuctionStatus.ENDED_NO_BIDS);
        } else {
            auction.setStatus(AuctionStatus.ACTIVE);
        }

        // Lock artwork status
        artwork.setStatus(ArtworkStatus.AUCTION_LISTED);
        artworkRepository.save(artwork);

        return auctionRepository.save(auction);
    }

    public Auction getAuctionById(Long id) {
        return auctionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auction not found with id: " + id));
    }

    public Page<Auction> searchAuctions(String query, AuctionStatus status, Pageable pageable) {
        return auctionRepository.searchAuctions(query, status, pageable);
    }

    public List<Auction> getActiveAuctions() {
        return auctionRepository.findByStatusOrderByEndTimeAsc(AuctionStatus.ACTIVE);
    }

    public List<Auction> getSellerAuctions(User seller) {
        return auctionRepository.findBySellerOrderByCreatedAtDesc(seller);
    }

    public List<Auction> getBidderAuctions(User bidder) {
        return auctionRepository.findAuctionsParticipatedBy(bidder);
    }

    public List<Bid> getAuctionBids(Long auctionId) {
        Auction auction = getAuctionById(auctionId);
        return bidRepository.findByAuctionOrderByBidTimeDesc(auction);
    }

    public List<Bid> getUserBids(User user) {
        return bidRepository.findByBidderOrderByBidTimeDesc(user);
    }

    @Transactional
    public synchronized Bid placeBid(Long auctionId, User bidder, AuctionDto.BidRequest request) {
        Auction auction = getAuctionById(auctionId);
        LocalDateTime now = LocalDateTime.now();

        // Check if auction is active or scheduled
        if (auction.getStatus() == AuctionStatus.SCHEDULED && !now.isBefore(auction.getStartTime())) {
            auction.setStatus(AuctionStatus.ACTIVE);
        }

        if (auction.getStatus() != AuctionStatus.ACTIVE) {
            throw new BadRequestException("Cannot place bid on an auction that is not active (Current status: " + auction.getStatus() + ").");
        }

        if (now.isBefore(auction.getStartTime())) {
            throw new BadRequestException("Auction has not started yet.");
        }

        if (now.isAfter(auction.getEndTime())) {
            // Auto close if time expired
            settleSingleAuction(auction);
            throw new BadRequestException("Auction has ended.");
        }

        if (auction.getSeller().getId().equals(bidder.getId())) {
            throw new BadRequestException("Artwork owners cannot bid on their own auctions.");
        }

        BigDecimal bidAmount = request.getAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal currentMinRequired;

        if (auction.getCurrentHighestBid() == null) {
            currentMinRequired = auction.getStartingPrice();
        } else {
            currentMinRequired = auction.getCurrentHighestBid().add(auction.getMinBidIncrement());
        }

        if (bidAmount.compareTo(currentMinRequired) < 0) {
            throw new BadRequestException("Bid amount $" + bidAmount + " must be at least $" + currentMinRequired);
        }

        // Unset previous winning bids
        List<Bid> prevBids = bidRepository.findByAuctionOrderByBidTimeDesc(auction);
        for (Bid b : prevBids) {
            if (b.isWinning()) {
                b.setWinning(false);
                bidRepository.save(b);
            }
        }

        Bid newBid = new Bid(auction, bidder, bidAmount);
        newBid.setWinning(true);
        Bid savedBid = bidRepository.save(newBid);

        auction.setCurrentHighestBid(bidAmount);
        auction.setHighestBidder(bidder);
        auction.setBidCount(auction.getBidCount() + 1);
        auctionRepository.save(auction);

        return savedBid;
    }

    @Transactional
    public synchronized void settleSingleAuction(Auction auction) {
        if (auction.isSettled()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        Artwork artwork = auction.getArtwork();

        if (auction.getCurrentHighestBid() == null || auction.getHighestBidder() == null) {
            auction.setStatus(AuctionStatus.ENDED_NO_BIDS);
            auction.setSettled(true);
            auction.setSettledAt(now);
            artwork.setStatus(ArtworkStatus.APPROVED);
            artworkRepository.save(artwork);
            auctionRepository.save(auction);
            return;
        }

        // Check reserve price if set
        if (auction.getReservePrice() != null && auction.getCurrentHighestBid().compareTo(auction.getReservePrice()) < 0) {
            auction.setStatus(AuctionStatus.ENDED_RESERVE_NOT_MET);
            auction.setSettled(true);
            auction.setSettledAt(now);
            artwork.setStatus(ArtworkStatus.APPROVED);
            artworkRepository.save(artwork);
            auctionRepository.save(auction);
            return;
        }

        // Auction won! Transfer artwork & generate purchase record
        auction.setStatus(AuctionStatus.ENDED_WON);
        auction.setSettled(true);
        auction.setSettledAt(now);

        BigDecimal pricePaid = auction.getCurrentHighestBid();
        BigDecimal feeRate = BigDecimal.valueOf(platformFeePercent).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal fee = pricePaid.multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal sellerPayout = pricePaid.subtract(fee);

        Purchase purchase = new Purchase();
        purchase.setOrderNumber("AUC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        purchase.setArtwork(artwork);
        purchase.setBuyer(auction.getHighestBidder());
        purchase.setSeller(auction.getSeller());
        purchase.setPricePaid(pricePaid);
        purchase.setPlatformFee(fee);
        purchase.setSellerPayout(sellerPayout);
        purchase.setPurchaseType("AUCTION_WIN");
        purchase.setPaymentStatus(PaymentStatus.SIMULATED_SUCCESS);
        purchase.setPaymentReference("SIM-AUC-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        purchase.setPurchaseDate(now);
        purchase.setBillingName(auction.getHighestBidder().getFullName());
        purchase.setBillingEmail(auction.getHighestBidder().getEmail());
        purchaseRepository.save(purchase);

        // Update artwork ownership
        artwork.setCurrentOwner(auction.getHighestBidder());
        artwork.setStatus(ArtworkStatus.SOLD);
        artworkRepository.save(artwork);

        auctionRepository.save(auction);
    }

    @Transactional
    public Auction cancelAuction(Long auctionId, User currentUser, String reason) {
        Auction auction = getAuctionById(auctionId);
        boolean isOwner = auction.getSeller().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ROLE_ADMIN;

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("You are not authorized to cancel this auction.");
        }

        if (auction.isSettled()) {
            throw new BadRequestException("Cannot cancel an already settled auction.");
        }

        auction.setStatus(AuctionStatus.CANCELLED);
        auction.setSettled(true);
        auction.setSettledAt(LocalDateTime.now());
        if (reason != null && !reason.isBlank()) {
            auction.setDescription(auction.getDescription() + " [Cancelled: " + reason + "]");
        }

        Artwork artwork = auction.getArtwork();
        artwork.setStatus(ArtworkStatus.APPROVED);
        artworkRepository.save(artwork);

        return auctionRepository.save(auction);
    }
}
