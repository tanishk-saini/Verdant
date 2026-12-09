package com.artexhibition.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Spring JDBC DAO for atomic SQL operations on the artworks table,
 * preventing race conditions during concurrent views and acquisitions.
 */
@Repository
public class ArtworkJdbcDao {

    private final JdbcTemplate jdbcTemplate;

    public ArtworkJdbcDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Atomically increments artwork views in SQL without loading or overwriting entity state.
     */
    public int incrementViewsAtomic(Long artworkId) {
        String sql = "UPDATE artworks SET views_count = views_count + 1 WHERE id = ?";
        return jdbcTemplate.update(sql, artworkId);
    }

    /**
     * Atomically transfers ownership and marks an artwork SOLD only if it is currently APPROVED and for sale.
     *
     * @return number of rows updated (1 if purchased, 0 if no longer available)
     */
    public int markArtworkSoldIfAvailable(Long artworkId, Long newOwnerId, LocalDateTime updatedAt) {
        String sql = """
                UPDATE artworks
                SET owner_id = ?,
                    status = 'SOLD',
                    for_sale = FALSE,
                    updated_at = ?
                WHERE id = ?
                  AND status = 'APPROVED'
                  AND for_sale = TRUE
                """;
        return jdbcTemplate.update(sql, newOwnerId, Timestamp.valueOf(updatedAt), artworkId);
    }

    /**
     * Atomically transfers ownership for an accepted negotiated offer when artwork is APPROVED.
     *
     * @return number of rows updated (1 if updated, 0 if artwork status changed concurrently)
     */
    public int markArtworkSoldFromOfferIfApproved(Long artworkId, Long newOwnerId, LocalDateTime updatedAt) {
        String sql = """
                UPDATE artworks
                SET owner_id = ?,
                    status = 'SOLD',
                    for_sale = FALSE,
                    updated_at = ?
                WHERE id = ?
                  AND status = 'APPROVED'
                """;
        return jdbcTemplate.update(sql, newOwnerId, Timestamp.valueOf(updatedAt), artworkId);
    }
}
