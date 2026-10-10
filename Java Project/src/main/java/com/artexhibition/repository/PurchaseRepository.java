package com.artexhibition.repository;

import com.artexhibition.model.Purchase;
import com.artexhibition.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    Optional<Purchase> findByOrderNumber(String orderNumber);
    List<Purchase> findByBuyerOrderByPurchaseDateDesc(User buyer);
    List<Purchase> findBySellerOrderByPurchaseDateDesc(User seller);
    List<Purchase> findAllByOrderByPurchaseDateDesc();

    @Query("SELECT p FROM Purchase p WHERE " +
           "(:query IS NULL OR LOWER(p.orderNumber) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.artwork.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.buyer.fullName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.seller.fullName) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Purchase> searchPurchases(@Param("query") String query, Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.pricePaid), 0) FROM Purchase p")
    BigDecimal sumTotalSalesVolume();

    @Query("SELECT COALESCE(SUM(p.platformFee), 0) FROM Purchase p")
    BigDecimal sumTotalPlatformFees();

    @Query("SELECT COALESCE(SUM(p.sellerPayout), 0) FROM Purchase p WHERE p.seller = :seller")
    BigDecimal sumTotalEarningsBySeller(@Param("seller") User seller);
}
