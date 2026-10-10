package com.artexhibition.controller;

import com.artexhibition.dto.ApiResponse;
import com.artexhibition.model.User;
import com.artexhibition.model.Wishlist;
import com.artexhibition.security.SecurityUtils;
import com.artexhibition.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Wishlist>>> getMyWishlist() {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(wishlistService.getUserWishlist(currentUser)));
    }

    @PostMapping("/{artworkId}")
    public ResponseEntity<ApiResponse<Wishlist>> addToWishlist(@PathVariable Long artworkId) {
        User currentUser = SecurityUtils.getCurrentUser();
        Wishlist item = wishlistService.addToWishlist(currentUser, artworkId);
        return ResponseEntity.ok(ApiResponse.ok("Artwork added to wishlist", item));
    }

    @DeleteMapping("/{artworkId}")
    public ResponseEntity<ApiResponse<Void>> removeFromWishlist(@PathVariable Long artworkId) {
        User currentUser = SecurityUtils.getCurrentUser();
        wishlistService.removeFromWishlist(currentUser, artworkId);
        return ResponseEntity.ok(ApiResponse.ok("Artwork removed from wishlist", null));
    }

    @GetMapping("/check/{artworkId}")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkWishlist(@PathVariable Long artworkId) {
        User currentUser = SecurityUtils.getCurrentUserOrNull();
        boolean inWishlist = wishlistService.isInWishlist(currentUser, artworkId);
        Map<String, Boolean> res = new HashMap<>();
        res.put("inWishlist", inWishlist);
        return ResponseEntity.ok(ApiResponse.ok(res));
    }
}
