package com.artexhibition.controller;

import com.artexhibition.dto.AnalyticsDto;
import com.artexhibition.dto.ApiResponse;
import com.artexhibition.dto.ArtworkDto;
import com.artexhibition.dto.AuthDto;
import com.artexhibition.dto.UserDto;
import com.artexhibition.model.*;
import com.artexhibition.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final ArtworkService artworkService;
    private final PurchaseService purchaseService;
    private final NotificationService notificationService;

    public AdminController(
            AdminService adminService,
            UserService userService,
            ArtworkService artworkService,
            PurchaseService purchaseService,
            NotificationService notificationService
    ) {
        this.adminService = adminService;
        this.userService = userService;
        this.artworkService = artworkService;
        this.purchaseService = purchaseService;
        this.notificationService = notificationService;
    }

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<AnalyticsDto.AdminStats>> getAnalytics() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAdminStats()));
    }

    @GetMapping("/analytics/categories")
    public ResponseEntity<ApiResponse<List<AnalyticsDto.CategoryBreakdown>>> getCategoryAnalytics() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getCategoryBreakdown()));
    }

    @GetMapping("/analytics/top-artists")
    public ResponseEntity<ApiResponse<List<AnalyticsDto.TopArtistStats>>> getTopArtists(
            @RequestParam(defaultValue = "5") int limit
    ) {
        int boundedLimit = Math.max(1, Math.min(limit, 25));
        return ResponseEntity.ok(ApiResponse.ok(adminService.getTopArtists(boundedLimit)));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<AuthDto.UserSummary>>> searchUsers(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> users = userService.searchUsers(query, role, pageable);
        Page<AuthDto.UserSummary> summaryPage = users.map(AuthDto.UserSummary::new);
        return ResponseEntity.ok(ApiResponse.ok(summaryPage));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<AuthDto.UserSummary>> updateUser(
            @PathVariable Long id,
            @RequestBody UserDto.AdminUserUpdateRequest request
    ) {
        User updated = userService.adminUpdateUser(id, request);
        return ResponseEntity.ok(ApiResponse.ok("User updated successfully", new AuthDto.UserSummary(updated)));
    }

    @GetMapping("/artworks/pending")
    public ResponseEntity<ApiResponse<List<Artwork>>> getPendingArtworks() {
        return ResponseEntity.ok(ApiResponse.ok(artworkService.getPendingArtworks()));
    }

    @GetMapping("/artworks")
    public ResponseEntity<ApiResponse<List<Artwork>>> getAllArtworks(
            @RequestParam(required = false) ArtworkStatus status
    ) {
        return ResponseEntity.ok(ApiResponse.ok(artworkService.getAllArtworksByStatus(status)));
    }

    @PostMapping("/artworks/{id}/moderate")
    public ResponseEntity<ApiResponse<Artwork>> moderateArtwork(
            @PathVariable Long id,
            @Valid @RequestBody ArtworkDto.ModerationRequest request
    ) {
        Artwork artwork = artworkService.moderateArtwork(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Artwork moderation status updated to " + request.getStatus(), artwork));
    }

    @GetMapping("/purchases")
    public ResponseEntity<ApiResponse<Page<Purchase>>> getAllPurchases(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "purchaseDate"));
        return ResponseEntity.ok(ApiResponse.ok(purchaseService.getAllPurchases(query, pageable)));
    }

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<List<SystemSetting>>> getSettings() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getSystemSettings()));
    }

    @PutMapping("/settings")
    public ResponseEntity<ApiResponse<SystemSetting>> updateSetting(@RequestBody Map<String, String> body) {
        String key = body.get("key");
        String value = body.get("value");
        SystemSetting setting = adminService.updateSystemSetting(key, value);
        return ResponseEntity.ok(ApiResponse.ok("Setting updated", setting));
    }

    @PostMapping("/announcements")
    public ResponseEntity<ApiResponse<Notification>> createAnnouncement(@RequestBody Map<String, String> body) {
        String title = body.get("title");
        String message = body.get("message");
        String link = body.getOrDefault("link", "/gallery.html");
        String targetRoleStr = body.get("targetRole");
        Role targetRole = (targetRoleStr != null && !targetRoleStr.isBlank()) ? Role.valueOf(targetRoleStr) : null;

        Notification notification = notificationService.broadcastNotification(targetRole, title, message, link);
        return ResponseEntity.ok(ApiResponse.ok("Announcement broadcasted successfully", notification));
    }
}
