package com.artexhibition.service;

import com.artexhibition.dto.ExhibitionDto;
import com.artexhibition.exception.BadRequestException;
import com.artexhibition.exception.ForbiddenException;
import com.artexhibition.exception.ResourceNotFoundException;
import com.artexhibition.model.*;
import com.artexhibition.repository.ArtworkRepository;
import com.artexhibition.repository.ExhibitionArtworkRepository;
import com.artexhibition.repository.ExhibitionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExhibitionService {

    private final ExhibitionRepository exhibitionRepository;
    private final ExhibitionArtworkRepository exhibitionArtworkRepository;
    private final ArtworkRepository artworkRepository;

    public ExhibitionService(
            ExhibitionRepository exhibitionRepository,
            ExhibitionArtworkRepository exhibitionArtworkRepository,
            ArtworkRepository artworkRepository
    ) {
        this.exhibitionRepository = exhibitionRepository;
        this.exhibitionArtworkRepository = exhibitionArtworkRepository;
        this.artworkRepository = artworkRepository;
    }

    @Transactional
    public Exhibition createExhibition(ExhibitionDto.CreateRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("Exhibition end date cannot be before the start date.");
        }

        Exhibition exhibition = new Exhibition();
        exhibition.setTitle(request.getTitle().trim());
        exhibition.setDescription(request.getDescription());
        exhibition.setCuratorStatement(request.getCuratorStatement());
        exhibition.setCoverImageUrl(request.getCoverImageUrl());
        exhibition.setStartDate(request.getStartDate());
        exhibition.setEndDate(request.getEndDate());
        exhibition.setLocationType(request.getLocationType() != null ? request.getLocationType() : "Virtual Online Hall");
        exhibition.setCreatedAt(LocalDateTime.now());

        // Determine status automatically based on dates if not specified as DRAFT
        LocalDateTime now = LocalDateTime.now();
        if (request.getStatus() != null && request.getStatus() == ExhibitionStatus.DRAFT) {
            exhibition.setStatus(ExhibitionStatus.DRAFT);
        } else if (now.isBefore(request.getStartDate())) {
            exhibition.setStatus(ExhibitionStatus.UPCOMING);
        } else if (now.isAfter(request.getEndDate())) {
            exhibition.setStatus(ExhibitionStatus.PAST);
        } else {
            exhibition.setStatus(ExhibitionStatus.ACTIVE);
        }

        return exhibitionRepository.save(exhibition);
    }

    @Transactional
    public Exhibition updateExhibition(Long id, ExhibitionDto.CreateRequest request) {
        Exhibition exhibition = getExhibitionById(id);
        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            exhibition.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            exhibition.setDescription(request.getDescription());
        }
        if (request.getCuratorStatement() != null) {
            exhibition.setCuratorStatement(request.getCuratorStatement());
        }
        if (request.getCoverImageUrl() != null && !request.getCoverImageUrl().isBlank()) {
            exhibition.setCoverImageUrl(request.getCoverImageUrl());
        }
        if (request.getStartDate() != null) {
            exhibition.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            exhibition.setEndDate(request.getEndDate());
        }
        if (request.getStatus() != null) {
            exhibition.setStatus(request.getStatus());
        }
        if (request.getLocationType() != null) {
            exhibition.setLocationType(request.getLocationType());
        }
        return exhibitionRepository.save(exhibition);
    }

    public Exhibition getExhibitionById(Long id) {
        return exhibitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibition not found with id: " + id));
    }

    public List<Exhibition> getAllExhibitions(ExhibitionStatus status) {
        if (status == null) {
            return exhibitionRepository.findAllByOrderByStartDateDesc();
        }
        return exhibitionRepository.findByStatusOrderByStartDateDesc(status);
    }

    public Page<Exhibition> searchExhibitions(String query, ExhibitionStatus status, Pageable pageable) {
        return exhibitionRepository.searchExhibitions(query, status, pageable);
    }

    // Artist submission to an exhibition
    @Transactional
    public ExhibitionArtwork submitArtworkToExhibition(User artist, ExhibitionDto.SubmissionRequest request) {
        Exhibition exhibition = getExhibitionById(request.getExhibitionId());
        if (exhibition.getStatus() == ExhibitionStatus.PAST || exhibition.getStatus() == ExhibitionStatus.CANCELLED) {
            throw new BadRequestException("Cannot submit artwork to a past or cancelled exhibition.");
        }

        Artwork artwork = artworkRepository.findById(request.getArtworkId())
                .orElseThrow(() -> new ResourceNotFoundException("Artwork not found with id: " + request.getArtworkId()));

        if (!artwork.getArtist().getId().equals(artist.getId()) && artist.getRole() != Role.ROLE_ADMIN) {
            throw new ForbiddenException("You can only submit your own artworks to exhibitions.");
        }

        if (artwork.getStatus() != ArtworkStatus.APPROVED && artist.getRole() != Role.ROLE_ADMIN) {
            throw new BadRequestException("Artwork must be approved before submitting to exhibitions.");
        }

        if (exhibitionArtworkRepository.existsByExhibitionAndArtwork(exhibition, artwork)) {
            throw new BadRequestException("This artwork has already been submitted to this exhibition.");
        }

        ExhibitionArtwork submission = new ExhibitionArtwork();
        submission.setExhibition(exhibition);
        submission.setArtwork(artwork);
        submission.setSubmittedBy(artist);
        submission.setCuratorNotes(request.getCuratorNotes());
        submission.setSubmissionDate(LocalDateTime.now());

        // Admin submissions are approved immediately
        if (artist.getRole() == Role.ROLE_ADMIN) {
            submission.setStatus(SubmissionStatus.APPROVED);
        } else {
            submission.setStatus(SubmissionStatus.PENDING);
        }

        return exhibitionArtworkRepository.save(submission);
    }

    public List<ExhibitionArtwork> getExhibitionCuratedArtworks(Long exhibitionId) {
        Exhibition exhibition = getExhibitionById(exhibitionId);
        return exhibitionArtworkRepository.findByExhibitionAndStatus(exhibition, SubmissionStatus.APPROVED);
    }

    public List<ExhibitionArtwork> getAllExhibitionSubmissions(Long exhibitionId) {
        Exhibition exhibition = getExhibitionById(exhibitionId);
        return exhibitionArtworkRepository.findByExhibitionOrderBySubmissionDateDesc(exhibition);
    }

    public List<ExhibitionArtwork> getArtistSubmissions(User artist) {
        return exhibitionArtworkRepository.findBySubmittedByOrderBySubmissionDateDesc(artist);
    }

    public List<ExhibitionArtwork> getPendingSubmissions() {
        return exhibitionArtworkRepository.findPendingSubmissions();
    }

    @Transactional
    public ExhibitionArtwork moderateSubmission(Long submissionId, ExhibitionDto.SubmissionModerationRequest request) {
        ExhibitionArtwork submission = exhibitionArtworkRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + submissionId));

        submission.setStatus(request.getStatus());
        if (request.getCuratorNotes() != null) {
            submission.setCuratorNotes(request.getCuratorNotes());
        }
        return exhibitionArtworkRepository.save(submission);
    }

    @Transactional
    public void autoUpdateExhibitionStatuses() {
        LocalDateTime now = LocalDateTime.now();
        List<Exhibition> toActivate = exhibitionRepository.findReadyToActivateExhibitions(now);
        for (Exhibition ex : toActivate) {
            ex.setStatus(ExhibitionStatus.ACTIVE);
            exhibitionRepository.save(ex);
        }

        List<Exhibition> toExpire = exhibitionRepository.findExpiredActiveExhibitions(now);
        for (Exhibition ex : toExpire) {
            ex.setStatus(ExhibitionStatus.PAST);
            exhibitionRepository.save(ex);
        }
    }
}
