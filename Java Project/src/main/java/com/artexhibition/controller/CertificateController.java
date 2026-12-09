package com.artexhibition.controller;

import com.artexhibition.model.Purchase;
import com.artexhibition.model.User;
import com.artexhibition.security.SecurityUtils;
import com.artexhibition.service.PurchaseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Server-side Java MVC controller rendering official printable Provenance Certificates
 * via Thymeleaf using live MySQL/JDBC purchase records.
 */
@Controller
public class CertificateController {

    private final PurchaseService purchaseService;

    public CertificateController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @GetMapping("/certificate/{orderNumber}")
    public String viewProvenanceCertificate(@PathVariable String orderNumber, Model model) {
        User currentUser = SecurityUtils.getCurrentUser();
        Purchase purchase = purchaseService.getPurchaseByOrderNumber(orderNumber, currentUser);
        model.addAttribute("purchase", purchase);
        model.addAttribute("artwork", purchase.getArtwork());
        model.addAttribute("buyer", purchase.getBuyer());
        model.addAttribute("seller", purchase.getSeller());
        return "certificate";
    }
}
