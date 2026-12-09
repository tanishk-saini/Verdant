package com.artexhibition.dao;

import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.DatabaseMetaData;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Spring JDBC DAO reporting live database engine metadata and table telemetry.
 */
@Repository
public class DatabaseHealthDao {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseHealthDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, Object> getDatabaseTelemetry() {
        Map<String, Object> info = new LinkedHashMap<>();

        jdbcTemplate.execute((ConnectionCallback<Void>) connection -> {
            DatabaseMetaData meta = connection.getMetaData();
            info.put("databaseProduct", meta.getDatabaseProductName());
            info.put("databaseVersion", meta.getDatabaseProductVersion());
            info.put("driverName", meta.getDriverName());
            info.put("driverVersion", meta.getDriverVersion());
            info.put("schemaCatalog", connection.getCatalog());
            info.put("connected", !connection.isClosed());
            return null;
        });

        Map<String, Long> tableCounts = new LinkedHashMap<>();
        tableCounts.put("users", countTable("users"));
        tableCounts.put("categories", countTable("categories"));
        tableCounts.put("artworks", countTable("artworks"));
        tableCounts.put("exhibitions", countTable("exhibitions"));
        tableCounts.put("auctions", countTable("auctions"));
        tableCounts.put("purchases", countTable("purchases"));
        info.put("tableCounts", tableCounts);

        return info;
    }

    private long countTable(String tableName) {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + tableName, Long.class);
        return count != null ? count : 0L;
    }
}
