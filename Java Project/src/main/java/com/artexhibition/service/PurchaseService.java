package com.artexhibition.service;

import com.artexhibition.dao.ArtworkJdbcDao;
import com.artexhibition.dto.PurchaseDto;
import com.artexhibition.exception.BadRequestException;
import com.artexhibition.exception.ForbiddenException;
import com.artexhibition.exception.ResourceNotFoundException;
import com.artexhibition.model.*;
import com.artexhibition.repository.ArtworkRepository;
import com.artexhibition.repository.NegotiationOfferRepository;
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
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final ArtworkRepository artworkRepository;
    private final NegotiationOfferRepository negotiationOfferRepository;
    private final ArtworkJdbcDao artworkJdbcDao;

    @Value("${app.platform-fee-percent:10.0}")
    private double platformFeePercent;

    public PurchaseService(
            PurchaseRepository purchaseRepository,
            ArtworkRepository artworkRepository,
            NegotiationOfferRepository negotiationOfferRepository,
            ArtworkJdbcDao artworkJdbcDao
    ) {
        this.purchaseRepository = purchaseRepository;
        this.artworkRepository = artworkRepository;
        this.negotiationOfferRepository = negotiationOfferRepository;
        this.artworkJdbcDao = artworkJdbcDao;
    }

    @Transactional
    public synchronized Purchase processDirectPurchase(User buyer, PurchaseDto.DirectCheckoutRequest request) {
        Artwork artwork = artworkRepository.findById(request.getArtworkId())
                .orElseThrow(() -> new ResourceNotFoundException("Artwork not found with id: " + request.getArtworkId()));

        if (artwork.getCurrentOwner().getId().equals(buyer.getId())) {
            throw new BadRequestException("You already own this artwork.");
        }

        if (artwork.getStatus() != ArtworkStatus.APPROVED || !artwork.isForSale()) {
            throw new BadRequestException("This artwork is not currently available for direct purchase.");
        }

        BigDecimal pricePaid = artwork.getFinalPrice();
        if (pricePaid == null || pricePaid.compareTo(BigDecimal.ZERO) <= 0) {
            pricePaid = artwork.getOriginalPrice();
        }

        BigDecimal feeRate = BigDecimal.valueOf(platformFeePercent).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal platformFee = pricePaid.multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal sellerPayout = pricePaid.subtract(platformFee);

        LocalDateTime now = LocalDateTime.now();
        int updatedRows = artworkJdbcDao.markArtworkSoldIfAvailable(artwork.getId(), buyer.getId(), now);
        if (updatedRows == 0) {
            throw new BadRequestException("This artwork is no longer available for direct purchase.");
        }

        Purchase purchase = new Purchase();
        purchase.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        purchase.setArtwork(artwork);
        purchase.setBuyer(buyer);
        purchase.setSeller(artwork.getCurrentOwner());
        purchase.setPricePaid(pricePaid);
        purchase.setPlatformFee(platformFee);
        purchase.setSellerPayout(sellerPayout);
        purchase.setPurchaseType("DIRECT_SALE");
        purchase.setPaymentStatus(PaymentStatus.SIMULATED_SUCCESS);
        purchase.setPaymentReference("SIM-PAY-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        purchase.setPurchaseDate(now);
        purchase.setBillingName(request.getBillingName().trim());
        purchase.setBillingEmail(request.getBillingEmail().trim());

        Purchase savedPurchase = purchaseRepository.save(purchase);

        artwork.setCurrentOwner(buyer);
        artwork.setStatus(ArtworkStatus.SOLD);
        artwork.setForSale(false);
        artwork.setUpdatedAt(now);

        return savedPurchase;
    }

    @Transactional
    public synchronized Purchase processNegotiatedPurchase(User buyer, PurchaseDto.NegotiatedCheckoutRequest request) {
        NegotiationOffer offer = negotiationOfferRepository.findById(request.getOfferId())
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found with id: " + request.getOfferId()));

        if (!offer.getOfferedBy().getId().equals(buyer.getId())) {
            throw new ForbiddenException("This accepted offer was made by another user.");
        }

        if (offer.getStatus() != OfferStatus.ACCEPTED) {
            throw new BadRequestException("This offer is not in ACCEPTED status (Current status: " + offer.getStatus() + ").");
        }

        Artwork artwork = offer.getArtwork();
        if (artwork.getStatus() != ArtworkStatus.APPROVED) {
            throw new BadRequestException("This artwork is no longer available for purchase.");
        }

        BigDecimal pricePaid = offer.getOfferAmount();
        BigDecimal feeRate = BigDecimal.valueOf(platformFeePercent).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal platformFee = pricePaid.multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal sellerPayout = pricePaid.subtract(platformFee);

        LocalDateTime now = LocalDateTime.now();
        int updatedRows = artworkJdbcDao.markArtworkSoldFromOfferIfApproved(artwork.getId(), buyer.getId(), now);
        if (updatedRows == 0) {
            throw new BadRequestException("This artwork is no longer available for purchase.");
        }

        Purchase purchase = new Purchase();
        purchase.setOrderNumber("ORD-NEG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        purchase.setArtwork(artwork);
        purchase.setBuyer(buyer);
        purchase.setSeller(offer.getOfferedTo());
        purchase.setPricePaid(pricePaid);
        purchase.setPlatformFee(platformFee);
        purchase.setSellerPayout(sellerPayout);
        purchase.setPurchaseType("NEGOTIATED_OFFER");
        purchase.setPaymentStatus(PaymentStatus.SIMULATED_SUCCESS);
        purchase.setPaymentReference("SIM-NEG-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        purchase.setPurchaseDate(now);
        purchase.setBillingName(request.getBillingName().trim());
        purchase.setBillingEmail(request.getBillingEmail().trim());

        Purchase savedPurchase = purchaseRepository.save(purchase);

        // Mark offer as fulfilled
        offer.setStatus(OfferStatus.PURCHASED);
        negotiationOfferRepository.save(offer);

        artwork.setCurrentOwner(buyer);
        artwork.setStatus(ArtworkStatus.SOLD);
        artwork.setForSale(false);
        artwork.setUpdatedAt(now);

        return savedPurchase;
    }

    public Purchase getPurchaseById(Long id, User currentUser) {
        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found with id: " + id));

        boolean isBuyer = purchase.getBuyer().getId().equals(currentUser.getId());
        boolean isSeller = purchase.getSeller().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ROLE_ADMIN;

        if (!isBuyer && !isSeller && !isAdmin) {
            throw new ForbiddenException("You are not authorized to view this transaction record.");
        }

        return purchase;
    }

    public Purchase getPurchaseByOrderNumber(String orderNumber, User currentUser) {
        Purchase purchase = purchaseRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found with order number: " + orderNumber));

        boolean isBuyer = purchase.getBuyer().getId().equals(currentUser.getId());
        boolean isSeller = purchase.getSeller().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ROLE_ADMIN;

        if (!isBuyer && !isSeller && !isAdmin) {
            throw new ForbiddenException("You are not authorized to view this transaction record.");
        }

        return purchase;
    }

    public List<Purchase> getBuyerPurchases(User buyer) {
        return purchaseRepository.findByBuyerOrderByPurchaseDateDesc(buyer);
    }

    public List<Purchase> getSellerSales(User seller) {
        return purchaseRepository.findBySellerOrderByPurchaseDateDesc(seller);
    }

    public Page<Purchase> getAllPurchases(String query, Pageable pageable) {
        return purchaseRepository.searchPurchases(query, pageable);
    }
}
