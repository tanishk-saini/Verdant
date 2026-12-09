package com.artexhibition.controller;

import com.artexhibition.dao.AnalyticsJdbcDao;
import com.artexhibition.dao.DatabaseHealthDao;
import com.artexhibition.dto.AnalyticsDto;
import com.artexhibition.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/system")
public class SystemController {

    private final AnalyticsJdbcDao analyticsJdbcDao;
    private final DatabaseHealthDao databaseHealthDao;

    public SystemController(AnalyticsJdbcDao analyticsJdbcDao, DatabaseHealthDao databaseHealthDao) {
        this.analyticsJdbcDao = analyticsJdbcDao;
        this.databaseHealthDao = databaseHealthDao;
    }

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<AnalyticsDto.PlatformOverview>> getPlatformOverview() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsJdbcDao.getPublicPlatformOverview()));
    }

    @GetMapping("/db-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDatabaseStatus() {
        return ResponseEntity.ok(ApiResponse.ok(databaseHealthDao.getDatabaseTelemetry()));
    }
}
