package com.artexhibition.controller;

import com.artexhibition.dto.ApiResponse;
import com.artexhibition.dto.ExhibitionDto;
import com.artexhibition.model.*;
import com.artexhibition.security.SecurityUtils;
import com.artexhibition.service.ExhibitionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exhibitions")
public class ExhibitionController {

    private final ExhibitionService exhibitionService;

    public ExhibitionController(ExhibitionService exhibitionService) {
        this.exhibitionService = exhibitionService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Exhibition>>> getAllExhibitions(
            @RequestParam(required = false) ExhibitionStatus status
    ) {
        return ResponseEntity.ok(ApiResponse.ok(exhibitionService.getAllExhibitions(status)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<Exhibition>>> searchExhibitions(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) ExhibitionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startDate"));
        return ResponseEntity.ok(ApiResponse.ok(exhibitionService.searchExhibitions(query, status, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Exhibition>> getExhibitionDetails(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(exhibitionService.getExhibitionById(id)));
    }

    @GetMapping("/{id}/artworks")
    public ResponseEntity<ApiResponse<List<ExhibitionArtwork>>> getExhibitionArtworks(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(exhibitionService.getExhibitionCuratedArtworks(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Exhibition>> createExhibition(
            @Valid @RequestBody ExhibitionDto.CreateRequest request
    ) {
        Exhibition exhibition = exhibitionService.createExhibition(request);
        return ResponseEntity.ok(ApiResponse.ok("Exhibition created successfully", exhibition));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Exhibition>> updateExhibition(
            @PathVariable Long id,
            @RequestBody ExhibitionDto.CreateRequest request
    ) {
        Exhibition exhibition = exhibitionService.updateExhibition(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Exhibition updated successfully", exhibition));
    }

    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<ExhibitionArtwork>> submitArtworkToExhibition(
            @Valid @RequestBody ExhibitionDto.SubmissionRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        ExhibitionArtwork submission = exhibitionService.submitArtworkToExhibition(currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Artwork submitted to exhibition for review", submission));
    }

    @GetMapping("/{id}/submissions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ExhibitionArtwork>>> getAllSubmissions(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(exhibitionService.getAllExhibitionSubmissions(id)));
    }

    @GetMapping("/submissions/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ExhibitionArtwork>>> getPendingSubmissions() {
        return ResponseEntity.ok(ApiResponse.ok(exhibitionService.getPendingSubmissions()));
    }

    @PostMapping("/submissions/{submissionId}/moderate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ExhibitionArtwork>> moderateSubmission(
            @PathVariable Long submissionId,
            @Valid @RequestBody ExhibitionDto.SubmissionModerationRequest request
    ) {
        ExhibitionArtwork result = exhibitionService.moderateSubmission(submissionId, request);
        return ResponseEntity.ok(ApiResponse.ok("Submission moderation status updated", result));
    }

    @GetMapping("/my-submissions")
    public ResponseEntity<ApiResponse<List<ExhibitionArtwork>>> getMySubmissions() {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(exhibitionService.getArtistSubmissions(currentUser)));
    }
}
