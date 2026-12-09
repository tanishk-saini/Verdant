package com.artexhibition.dao;

import com.artexhibition.dto.AnalyticsDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Spring JDBC DAO executing native SQL aggregation and reporting queries
 * against the relational MySQL / H2 schema.
 */
@Repository
public class AnalyticsJdbcDao {

    private final JdbcTemplate jdbcTemplate;

    public AnalyticsJdbcDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public AnalyticsDto.AdminStats getAdminStats() {
        AnalyticsDto.AdminStats stats = new AnalyticsDto.AdminStats();

        stats.setTotalUsers(queryCount("SELECT COUNT(*) FROM users"));
        stats.setTotalArtists(queryCount("SELECT COUNT(*) FROM users WHERE role = 'ROLE_ARTIST'"));
        stats.setTotalCollectors(queryCount("SELECT COUNT(*) FROM users WHERE role = 'ROLE_COLLECTOR'"));
        stats.setTotalArtworks(queryCount("SELECT COUNT(*) FROM artworks"));
        stats.setPendingArtworks(queryCount("SELECT COUNT(*) FROM artworks WHERE status = 'PENDING_APPROVAL'"));
        stats.setApprovedArtworks(queryCount("SELECT COUNT(*) FROM artworks WHERE status = 'APPROVED'"));
        stats.setTotalExhibitions(queryCount("SELECT COUNT(*) FROM exhibitions"));
        stats.setActiveExhibitions(queryCount("SELECT COUNT(*) FROM exhibitions WHERE status = 'ACTIVE'"));
        stats.setActiveAuctions(queryCount("SELECT COUNT(*) FROM auctions WHERE status = 'ACTIVE'"));
        stats.setTotalPurchases(queryCount("SELECT COUNT(*) FROM purchases"));

        BigDecimal volume = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(price_paid), 0) FROM purchases", BigDecimal.class);
        BigDecimal fees = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(platform_fee), 0) FROM purchases", BigDecimal.class);

        stats.setTotalSalesVolume(volume != null ? volume : BigDecimal.ZERO);
        stats.setTotalPlatformFees(fees != null ? fees : BigDecimal.ZERO);
        return stats;
    }

    public AnalyticsDto.PlatformOverview getPublicPlatformOverview() {
        AnalyticsDto.PlatformOverview overview = new AnalyticsDto.PlatformOverview();
        overview.setApprovedArtworks(queryCount("SELECT COUNT(*) FROM artworks WHERE status = 'APPROVED'"));
        overview.setActiveExhibitions(queryCount("SELECT COUNT(*) FROM exhibitions WHERE status IN ('ACTIVE', 'UPCOMING')"));
        overview.setActiveAuctions(queryCount("SELECT COUNT(*) FROM auctions WHERE status = 'ACTIVE'"));
        overview.setArtistStudios(queryCount("SELECT COUNT(*) FROM users WHERE role = 'ROLE_ARTIST' AND active = TRUE"));
        return overview;
    }

    public List<AnalyticsDto.CategoryBreakdown> getCategoryBreakdown() {
        String sql = """
                SELECT c.id AS category_id,
                       c.name AS category_name,
                       COUNT(a.id) AS artwork_count,
                       COALESCE(SUM(CASE WHEN a.status = 'APPROVED' THEN 1 ELSE 0 END), 0) AS approved_count,
                       COALESCE(AVG(a.final_price), 0) AS avg_price,
                       COALESCE(SUM(a.views_count), 0) AS total_views
                FROM categories c
                LEFT JOIN artworks a ON a.category_id = c.id
                GROUP BY c.id, c.name, c.display_order
                ORDER BY artwork_count DESC, c.display_order ASC
                """;

        RowMapper<AnalyticsDto.CategoryBreakdown> mapper = (rs, rowNum) -> {
            AnalyticsDto.CategoryBreakdown item = new AnalyticsDto.CategoryBreakdown();
            item.setCategoryId(rs.getLong("category_id"));
            item.setCategoryName(rs.getString("category_name"));
            item.setArtworkCount(rs.getLong("artwork_count"));
            item.setApprovedCount(rs.getLong("approved_count"));
            BigDecimal avg = rs.getBigDecimal("avg_price");
            item.setAveragePrice(avg != null ? avg.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            item.setTotalViews(rs.getLong("total_views"));
            return item;
        };

        return jdbcTemplate.query(sql, mapper);
    }

    public List<AnalyticsDto.TopArtistStats> getTopArtists(int limit) {
        String sql = """
                SELECT u.id AS artist_id,
                       u.full_name,
                       u.location,
                       (SELECT COUNT(*) FROM artworks a WHERE a.artist_id = u.id) AS artworks_count,
                       (SELECT COUNT(*) FROM purchases p WHERE p.seller_id = u.id) AS sales_count,
                       (SELECT COALESCE(SUM(p.seller_payout), 0) FROM purchases p WHERE p.seller_id = u.id) AS total_earnings
                FROM users u
                WHERE u.role = 'ROLE_ARTIST'
                ORDER BY total_earnings DESC, sales_count DESC, artworks_count DESC
                LIMIT ?
                """;

        RowMapper<AnalyticsDto.TopArtistStats> mapper = (rs, rowNum) -> {
            AnalyticsDto.TopArtistStats artist = new AnalyticsDto.TopArtistStats();
            artist.setArtistId(rs.getLong("artist_id"));
            artist.setFullName(rs.getString("full_name"));
            artist.setLocation(rs.getString("location"));
            artist.setArtworksCount(rs.getLong("artworks_count"));
            artist.setSalesCount(rs.getLong("sales_count"));
            BigDecimal earnings = rs.getBigDecimal("total_earnings");
            artist.setTotalEarnings(earnings != null ? earnings.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            return artist;
        };

        return jdbcTemplate.query(sql, mapper, limit);
    }

    private long queryCount(String sql) {
        Long count = jdbcTemplate.queryForObject(sql, Long.class);
        return count != null ? count : 0L;
    }
}
