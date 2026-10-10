package com.artexhibition.repository;

import com.artexhibition.model.Artwork;
import com.artexhibition.model.ArtworkStatus;
import com.artexhibition.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ArtworkRepository extends JpaRepository<Artwork, Long> {

    List<Artwork> findByArtistOrderByCreatedAtDesc(User artist);
    List<Artwork> findByCurrentOwnerOrderByCreatedAtDesc(User currentOwner);
    List<Artwork> findByStatusOrderByCreatedAtDesc(ArtworkStatus status);
    long countByStatus(ArtworkStatus status);

    @Query("SELECT a FROM Artwork a WHERE " +
           "(:status IS NULL OR a.status = :status) AND " +
           "(:categoryId IS NULL OR a.category.id = :categoryId) AND " +
           "(:artistId IS NULL OR a.artist.id = :artistId) AND " +
           "(:minPrice IS NULL OR a.finalPrice >= :minPrice) AND " +
           "(:maxPrice IS NULL OR a.finalPrice <= :maxPrice) AND " +
           "(:forSale IS NULL OR a.forSale = :forSale) AND " +
           "(:discountedOnly IS NULL OR (:discountedOnly = true AND a.discountPercent > 0) OR :discountedOnly = false) AND " +
           "(:query IS NULL OR (" +
               "LOWER(a.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
               "LOWER(a.artist.fullName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
               "LOWER(a.medium) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
               "LOWER(a.description) LIKE LOWER(CONCAT('%', :query, '%'))" +
           "))")
    Page<Artwork> findGalleryArtworks(
            @Param("query") String query,
            @Param("status") ArtworkStatus status,
            @Param("categoryId") Long categoryId,
            @Param("artistId") Long artistId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("forSale") Boolean forSale,
            @Param("discountedOnly") Boolean discountedOnly,
            Pageable pageable
    );

    @Query("SELECT a FROM Artwork a WHERE a.artist.id = :artistId AND a.status = 'APPROVED' ORDER BY a.createdAt DESC")
    List<Artwork> findApprovedByArtistId(@Param("artistId") Long artistId);
}
