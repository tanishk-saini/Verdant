package com.artexhibition.controller;

import com.artexhibition.dto.ApiResponse;
import com.artexhibition.dto.AuctionDto;
import com.artexhibition.model.*;
import com.artexhibition.security.SecurityUtils;
import com.artexhibition.service.AuctionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auctions")
public class AuctionController {

    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Auction>>> getActiveAuctions() {
        return ResponseEntity.ok(ApiResponse.ok(auctionService.getActiveAuctions()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<Auction>>> searchAuctions(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) AuctionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "endTime"));
        return ResponseEntity.ok(ApiResponse.ok(auctionService.searchAuctions(query, status, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Auction>> getAuctionDetails(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(auctionService.getAuctionById(id)));
    }

    @GetMapping("/{id}/bids")
    public ResponseEntity<ApiResponse<List<Bid>>> getAuctionBids(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(auctionService.getAuctionBids(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Auction>> createAuction(
            @Valid @RequestBody AuctionDto.CreateRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        Auction auction = auctionService.createAuction(currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Auction created successfully", auction));
    }

    @PostMapping("/{id}/bid")
    public ResponseEntity<ApiResponse<Bid>> placeBid(
            @PathVariable Long id,
            @Valid @RequestBody AuctionDto.BidRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        Bid bid = auctionService.placeBid(id, currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Bid placed successfully", bid));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Auction>> cancelAuction(
            @PathVariable Long id,
            @RequestParam(required = false) String reason
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        Auction auction = auctionService.cancelAuction(id, currentUser, reason);
        return ResponseEntity.ok(ApiResponse.ok("Auction cancelled", auction));
    }

    @GetMapping("/my-auctions")
    public ResponseEntity<ApiResponse<List<Auction>>> getMyAuctions() {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(auctionService.getSellerAuctions(currentUser)));
    }

    @GetMapping("/my-bids")
    public ResponseEntity<ApiResponse<List<Bid>>> getMyBids() {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(auctionService.getUserBids(currentUser)));
    }

    @GetMapping("/my-participated-auctions")
    public ResponseEntity<ApiResponse<List<Auction>>> getMyParticipatedAuctions() {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(auctionService.getBidderAuctions(currentUser)));
    }
}
