package com.artexhibition;

import com.artexhibition.dao.AnalyticsJdbcDao;
import com.artexhibition.dao.ArtworkJdbcDao;
import com.artexhibition.dao.DatabaseHealthDao;
import com.artexhibition.dto.AnalyticsDto;
import com.artexhibition.dto.PurchaseDto;
import com.artexhibition.exception.BadRequestException;
import com.artexhibition.model.Artwork;
import com.artexhibition.model.ArtworkStatus;
import com.artexhibition.model.Purchase;
import com.artexhibition.model.User;
import com.artexhibition.repository.ArtworkRepository;
import com.artexhibition.repository.UserRepository;
import com.artexhibition.security.CustomUserDetails;
import com.artexhibition.service.PurchaseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ArtExhibitionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnalyticsJdbcDao analyticsJdbcDao;

    @Autowired
    private ArtworkJdbcDao artworkJdbcDao;

    @Autowired
    private DatabaseHealthDao databaseHealthDao;

    @Autowired
    private ArtworkRepository artworkRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PurchaseService purchaseService;

    @Test
    void jdbcAnalyticsAndTelemetryWorkAgainstSeededData() {
        AnalyticsDto.AdminStats stats = analyticsJdbcDao.getAdminStats();
        assertThat(stats.getTotalUsers()).isGreaterThanOrEqualTo(5);
        assertThat(stats.getTotalArtworks()).isGreaterThanOrEqualTo(1);

        List<AnalyticsDto.CategoryBreakdown> categories = analyticsJdbcDao.getCategoryBreakdown();
        assertThat(categories).isNotEmpty();

        List<AnalyticsDto.TopArtistStats> artists = analyticsJdbcDao.getTopArtists(5);
        assertThat(artists).isNotEmpty();

        Map<String, Object> telemetry = databaseHealthDao.getDatabaseTelemetry();
        assertThat(telemetry.get("connected")).isEqualTo(true);
        assertThat(telemetry).containsKey("tableCounts");
    }

    @Test
    void jdbcViewIncrementAndAtomicPurchasePreventDoubleSale() {
        Artwork available = artworkRepository.findByStatusOrderByCreatedAtDesc(ArtworkStatus.APPROVED)
                .stream()
                .filter(Artwork::isForSale)
                .findFirst()
                .orElseThrow();
        assertThat(available.getImageUrl()).startsWith("data:image/svg+xml;utf8,%3Csvg%20");
        assertThat(available.getImageUrl().substring(available.getImageUrl().indexOf(',') + 1)).doesNotContain("+");

        long beforeViews = available.getViewsCount();
        int viewUpdated = artworkJdbcDao.incrementViewsAtomic(available.getId());
        assertThat(viewUpdated).isEqualTo(1);
        Artwork reloaded = artworkRepository.findById(available.getId()).orElseThrow();
        assertThat(reloaded.getViewsCount()).isEqualTo(beforeViews + 1);

        User buyer = userRepository.findByEmail("david.miller@art.com").orElseThrow();
        PurchaseDto.DirectCheckoutRequest req = new PurchaseDto.DirectCheckoutRequest();
        req.setArtworkId(available.getId());
        req.setBillingName("David Miller");
        req.setBillingEmail("david.miller@art.com");
        req.setPaymentMethod("SIMULATED_CARD");
        req.setCardNumberLast4("4242");

        Purchase purchase = purchaseService.processDirectPurchase(buyer, req);
        assertThat(purchase.getOrderNumber()).startsWith("ORD-");

        User secondBuyer = userRepository.findByEmail("olivia.taylor@art.com").orElseThrow();
        assertThatThrownBy(() -> purchaseService.processDirectPurchase(secondBuyer, req))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void publicOverviewEndpointReturnsLiveCounts() throws Exception {
        mockMvc.perform(get("/api/system/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.approvedArtworks").isNumber());
    }

    @Test
    @WithMockUser(username = "admin@artexhibition.com", roles = {"ADMIN"})
    void adminEndpointsExposeJdbcTelemetryAndBreakdowns() throws Exception {
        mockMvc.perform(get("/api/system/db-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.connected").value(true));

        mockMvc.perform(get("/api/admin/analytics/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/admin/analytics/top-artists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void thymeleafCertificateRendersForAuthorizedBuyer() throws Exception {
        User buyer = userRepository.findByEmail("david.miller@art.com").orElseThrow();
        List<Purchase> purchases = purchaseService.getBuyerPurchases(buyer);
        if (purchases.isEmpty()) {
            Artwork available = artworkRepository.findByStatusOrderByCreatedAtDesc(ArtworkStatus.APPROVED)
                    .stream()
                    .filter(Artwork::isForSale)
                    .findFirst()
                    .orElseThrow();
            PurchaseDto.DirectCheckoutRequest req = new PurchaseDto.DirectCheckoutRequest();
            req.setArtworkId(available.getId());
            req.setBillingName("David Miller");
            req.setBillingEmail("david.miller@art.com");
            purchaseService.processDirectPurchase(buyer, req);
            purchases = purchaseService.getBuyerPurchases(buyer);
        }

        String orderNumber = purchases.get(0).getOrderNumber();
        mockMvc.perform(get("/certificate/" + orderNumber).with(user(new CustomUserDetails(buyer))))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(orderNumber)))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Official Provenance")));
    }
}
