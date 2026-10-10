package com.artexhibition.controller;

import com.artexhibition.dto.ApiResponse;
import com.artexhibition.dto.ArtworkDto;
import com.artexhibition.model.Artwork;
import com.artexhibition.model.User;
import com.artexhibition.security.SecurityUtils;
import com.artexhibition.service.ArtworkService;
import com.artexhibition.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/artworks")
public class ArtworkController {

    private final ArtworkService artworkService;
    private final UserService userService;

    public ArtworkController(ArtworkService artworkService, UserService userService) {
        this.artworkService = artworkService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<Artwork>>> getGallery(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long artistId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean forSale,
            @RequestParam(required = false) Boolean discountedOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "newest") String sortBy
    ) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        if ("price_asc".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "finalPrice");
        } else if ("price_desc".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "finalPrice");
        } else if ("popular".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "viewsCount");
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Artwork> results = artworkService.getGalleryArtworks(
                query, categoryId, artistId, minPrice, maxPrice, forSale, discountedOnly, pageable
        );
        return ResponseEntity.ok(ApiResponse.ok(results));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Artwork>> getArtworkDetails(@PathVariable Long id) {
        Artwork artwork = artworkService.viewArtworkDetails(id);
        return ResponseEntity.ok(ApiResponse.ok(artwork));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Artwork>> createArtwork(
            @Valid @RequestBody ArtworkDto.CreateRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        Artwork artwork = artworkService.createArtwork(currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Artwork uploaded successfully", artwork));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Artwork>> updateArtwork(
            @PathVariable Long id,
            @RequestBody ArtworkDto.UpdateRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        Artwork artwork = artworkService.updateArtwork(id, currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Artwork updated successfully", artwork));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteArtwork(@PathVariable Long id) {
        User currentUser = SecurityUtils.getCurrentUser();
        artworkService.deleteArtwork(id, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Artwork deleted successfully", null));
    }

    @GetMapping("/artist/{artistId}")
    public ResponseEntity<ApiResponse<List<Artwork>>> getArtistPortfolio(@PathVariable Long artistId) {
        List<Artwork> artworks = artworkService.getApprovedArtworksByArtistId(artistId);
        return ResponseEntity.ok(ApiResponse.ok(artworks));
    }

    @GetMapping("/my-artworks")
    public ResponseEntity<ApiResponse<List<Artwork>>> getMyArtworks() {
        User currentUser = SecurityUtils.getCurrentUser();
        List<Artwork> artworks = artworkService.getArtworksByArtist(currentUser);
        return ResponseEntity.ok(ApiResponse.ok(artworks));
    }

    @GetMapping("/my-collection")
    public ResponseEntity<ApiResponse<List<Artwork>>> getMyCollection() {
        User currentUser = SecurityUtils.getCurrentUser();
        List<Artwork> artworks = artworkService.getArtworksByOwner(currentUser);
        return ResponseEntity.ok(ApiResponse.ok(artworks));
    }
}
