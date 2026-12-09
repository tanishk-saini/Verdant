package com.artexhibition.service;

import com.artexhibition.dao.AnalyticsJdbcDao;
import com.artexhibition.dto.AnalyticsDto;
import com.artexhibition.model.SystemSetting;
import com.artexhibition.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final AnalyticsJdbcDao analyticsJdbcDao;
    private final SystemSettingRepository systemSettingRepository;

    public AdminService(
            AnalyticsJdbcDao analyticsJdbcDao,
            SystemSettingRepository systemSettingRepository
    ) {
        this.analyticsJdbcDao = analyticsJdbcDao;
        this.systemSettingRepository = systemSettingRepository;
    }

    public AnalyticsDto.AdminStats getAdminStats() {
        return analyticsJdbcDao.getAdminStats();
    }

    public List<AnalyticsDto.CategoryBreakdown> getCategoryBreakdown() {
        return analyticsJdbcDao.getCategoryBreakdown();
    }

    public List<AnalyticsDto.TopArtistStats> getTopArtists(int limit) {
        return analyticsJdbcDao.getTopArtists(limit);
    }

    public List<SystemSetting> getSystemSettings() {
        return systemSettingRepository.findAll();
    }

    @Transactional
    public SystemSetting updateSystemSetting(String key, String value) {
        SystemSetting setting = systemSettingRepository.findBySettingKey(key)
                .orElse(new SystemSetting(key, value, "Custom setting"));
        setting.setSettingValue(value);
        return systemSettingRepository.save(setting);
    }
}
