package com.artexhibition.controller;

import com.artexhibition.dto.ApiResponse;
import com.artexhibition.dto.PurchaseDto;
import com.artexhibition.model.Purchase;
import com.artexhibition.model.User;
import com.artexhibition.security.SecurityUtils;
import com.artexhibition.service.PurchaseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping("/direct")
    public ResponseEntity<ApiResponse<Purchase>> processDirectPurchase(
            @Valid @RequestBody PurchaseDto.DirectCheckoutRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        Purchase purchase = purchaseService.processDirectPurchase(currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Artwork purchased successfully! Congratulations on your new acquisition.", purchase));
    }

    @PostMapping("/negotiated")
    public ResponseEntity<ApiResponse<Purchase>> processNegotiatedPurchase(
            @Valid @RequestBody PurchaseDto.NegotiatedCheckoutRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        Purchase purchase = purchaseService.processNegotiatedPurchase(currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Negotiated artwork purchase completed successfully!", purchase));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Purchase>> getPurchaseReceipt(@PathVariable Long id) {
        User currentUser = SecurityUtils.getCurrentUser();
        Purchase purchase = purchaseService.getPurchaseById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(purchase));
    }

    @GetMapping("/order/{orderNumber}")
    public ResponseEntity<ApiResponse<Purchase>> getPurchaseByOrderNumber(@PathVariable String orderNumber) {
        User currentUser = SecurityUtils.getCurrentUser();
        Purchase purchase = purchaseService.getPurchaseByOrderNumber(orderNumber, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(purchase));
    }

    @GetMapping("/my-purchases")
    public ResponseEntity<ApiResponse<List<Purchase>>> getMyPurchases() {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(purchaseService.getBuyerPurchases(currentUser)));
    }

    @GetMapping("/my-sales")
    public ResponseEntity<ApiResponse<List<Purchase>>> getMySales() {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(purchaseService.getSellerSales(currentUser)));
    }
}
