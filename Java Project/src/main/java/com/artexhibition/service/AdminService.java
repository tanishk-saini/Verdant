package com.artexhibition.service;

import com.artexhibition.dto.AnalyticsDto;
import com.artexhibition.model.*;
import com.artexhibition.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ArtworkRepository artworkRepository;
    private final ExhibitionRepository exhibitionRepository;
    private final AuctionRepository auctionRepository;
    private final PurchaseRepository purchaseRepository;
    private final SystemSettingRepository systemSettingRepository;

    public AdminService(
            UserRepository userRepository,
            ArtworkRepository artworkRepository,
            ExhibitionRepository exhibitionRepository,
            AuctionRepository auctionRepository,
            PurchaseRepository purchaseRepository,
            SystemSettingRepository systemSettingRepository
    ) {
        this.userRepository = userRepository;
        this.artworkRepository = artworkRepository;
        this.exhibitionRepository = exhibitionRepository;
        this.auctionRepository = auctionRepository;
        this.purchaseRepository = purchaseRepository;
        this.systemSettingRepository = systemSettingRepository;
    }

    public AnalyticsDto.AdminStats getAdminStats() {
        AnalyticsDto.AdminStats stats = new AnalyticsDto.AdminStats();
        stats.setTotalUsers(userRepository.count());
        stats.setTotalArtists(userRepository.countByRole(Role.ROLE_ARTIST));
        stats.setTotalCollectors(userRepository.countByRole(Role.ROLE_COLLECTOR));
        stats.setTotalArtworks(artworkRepository.count());
        stats.setPendingArtworks(artworkRepository.countByStatus(ArtworkStatus.PENDING_APPROVAL));
        stats.setApprovedArtworks(artworkRepository.countByStatus(ArtworkStatus.APPROVED));
        stats.setTotalExhibitions(exhibitionRepository.count());
        stats.setActiveExhibitions(exhibitionRepository.countByStatus(ExhibitionStatus.ACTIVE));
        stats.setActiveAuctions(auctionRepository.countByStatus(AuctionStatus.ACTIVE));
        stats.setTotalPurchases(purchaseRepository.count());

        BigDecimal volume = purchaseRepository.sumTotalSalesVolume();
        stats.setTotalSalesVolume(volume != null ? volume : BigDecimal.ZERO);

        BigDecimal fees = purchaseRepository.sumTotalPlatformFees();
        stats.setTotalPlatformFees(fees != null ? fees : BigDecimal.ZERO);

        return stats;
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
