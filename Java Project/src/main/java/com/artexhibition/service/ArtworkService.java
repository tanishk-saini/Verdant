package com.artexhibition.service;

import com.artexhibition.dao.ArtworkJdbcDao;
import com.artexhibition.dto.ArtworkDto;
import com.artexhibition.exception.BadRequestException;
import com.artexhibition.exception.ForbiddenException;
import com.artexhibition.exception.ResourceNotFoundException;
import com.artexhibition.model.*;
import com.artexhibition.repository.ArtworkRepository;
import com.artexhibition.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArtworkService {

    private final ArtworkRepository artworkRepository;
    private final CategoryRepository categoryRepository;
    private final ArtworkJdbcDao artworkJdbcDao;

    public ArtworkService(
            ArtworkRepository artworkRepository,
            CategoryRepository categoryRepository,
            ArtworkJdbcDao artworkJdbcDao
    ) {
        this.artworkRepository = artworkRepository;
        this.categoryRepository = categoryRepository;
        this.artworkJdbcDao = artworkJdbcDao;
    }

    @Transactional
    public Artwork createArtwork(User artist, ArtworkDto.CreateRequest request) {
        Artwork artwork = new Artwork();
        artwork.setTitle(request.getTitle().trim());
        artwork.setDescription(request.getDescription());
        artwork.setImageUrl(request.getImageUrl());
        artwork.setThumbnailUrl(request.getThumbnailUrl() != null ? request.getThumbnailUrl() : request.getImageUrl());
        artwork.setArtist(artist);
        artwork.setCurrentOwner(artist);
        artwork.setMedium(request.getMedium());
        artwork.setDimensions(request.getDimensions());
        artwork.setYearCreated(request.getYearCreated());
        artwork.setOriginalPrice(request.getOriginalPrice());
        artwork.setDiscountPercent(request.getDiscountPercent() != null ? request.getDiscountPercent() : BigDecimal.ZERO);
        artwork.setForSale(request.isForSale());
        artwork.setCreatedAt(LocalDateTime.now());

        // Admin uploads are automatically approved; artist uploads require moderation
        if (artist.getRole() == Role.ROLE_ADMIN) {
            artwork.setStatus(ArtworkStatus.APPROVED);
        } else {
            artwork.setStatus(ArtworkStatus.PENDING_APPROVAL);
        }

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
            artwork.setCategory(category);
        }

        artwork.recalculateFinalPrice();
        return artworkRepository.save(artwork);
    }

    @Transactional
    public Artwork updateArtwork(Long artworkId, User currentUser, ArtworkDto.UpdateRequest request) {
        Artwork artwork = getArtworkById(artworkId);

        boolean isOwner = artwork.getCurrentOwner().getId().equals(currentUser.getId());
        boolean isArtist = artwork.getArtist().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ROLE_ADMIN;

        if (!isOwner && !isArtist && !isAdmin) {
            throw new ForbiddenException("You are not authorized to update this artwork.");
        }

        if (artwork.getStatus() == ArtworkStatus.SOLD) {
            throw new BadRequestException("Sold artworks cannot be modified.");
        }
        if (artwork.getStatus() == ArtworkStatus.AUCTION_LISTED) {
            throw new BadRequestException("Artworks currently in active auction cannot be modified.");
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            artwork.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            artwork.setDescription(request.getDescription());
        }
        if (request.getImageUrl() != null && !request.getImageUrl().isBlank()) {
            artwork.setImageUrl(request.getImageUrl());
        }
        if (request.getThumbnailUrl() != null) {
            artwork.setThumbnailUrl(request.getThumbnailUrl());
        }
        if (request.getMedium() != null) {
            artwork.setMedium(request.getMedium());
        }
        if (request.getDimensions() != null) {
            artwork.setDimensions(request.getDimensions());
        }
        if (request.getYearCreated() != null) {
            artwork.setYearCreated(request.getYearCreated());
        }
        if (request.getOriginalPrice() != null) {
            artwork.setOriginalPrice(request.getOriginalPrice());
        }
        if (request.getDiscountPercent() != null) {
            artwork.setDiscountPercent(request.getDiscountPercent());
        }
        if (request.getForSale() != null) {
            artwork.setForSale(request.getForSale());
        }
        if (request.getStatus() != null && isAdmin) {
            artwork.setStatus(request.getStatus());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
            artwork.setCategory(category);
        }

        artwork.setUpdatedAt(LocalDateTime.now());
        artwork.recalculateFinalPrice();
        return artworkRepository.save(artwork);
    }

    @Transactional
    public void deleteArtwork(Long artworkId, User currentUser) {
        Artwork artwork = getArtworkById(artworkId);

        boolean isOwner = artwork.getCurrentOwner().getId().equals(currentUser.getId());
        boolean isArtist = artwork.getArtist().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ROLE_ADMIN;

        if (!isOwner && !isArtist && !isAdmin) {
            throw new ForbiddenException("You are not authorized to delete this artwork.");
        }

        if (artwork.getStatus() == ArtworkStatus.SOLD) {
            throw new BadRequestException("Sold artworks cannot be deleted as they form part of purchase provenance.");
        }
        if (artwork.getStatus() == ArtworkStatus.AUCTION_LISTED) {
            throw new BadRequestException("Artworks currently on auction cannot be deleted.");
        }

        artworkRepository.delete(artwork);
    }

    public Artwork getArtworkById(Long id) {
        return artworkRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Artwork not found with id: " + id));
    }

    @Transactional
    public Artwork viewArtworkDetails(Long id) {
        Artwork artwork = getArtworkById(id);
        artworkJdbcDao.incrementViewsAtomic(id);
        artwork.setViewsCount(artwork.getViewsCount() + 1);
        return artwork;
    }

    public Page<Artwork> getGalleryArtworks(
            String query,
            Long categoryId,
            Long artistId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean forSale,
            Boolean discountedOnly,
            Pageable pageable
    ) {
        return artworkRepository.findGalleryArtworks(
                query,
                ArtworkStatus.APPROVED,
                categoryId,
                artistId,
                minPrice,
                maxPrice,
                forSale,
                discountedOnly,
                pageable
        );
    }

    public List<Artwork> getArtworksByArtist(User artist) {
        return artworkRepository.findByArtistOrderByCreatedAtDesc(artist);
    }

    public List<Artwork> getArtworksByOwner(User owner) {
        return artworkRepository.findByCurrentOwnerOrderByCreatedAtDesc(owner);
    }

    public List<Artwork> getApprovedArtworksByArtistId(Long artistId) {
        return artworkRepository.findApprovedByArtistId(artistId);
    }

    // Admin moderation
    public List<Artwork> getPendingArtworks() {
        return artworkRepository.findByStatusOrderByCreatedAtDesc(ArtworkStatus.PENDING_APPROVAL);
    }

    public List<Artwork> getAllArtworksByStatus(ArtworkStatus status) {
        if (status == null) {
            return artworkRepository.findAll();
        }
        return artworkRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional
    public Artwork moderateArtwork(Long artworkId, ArtworkDto.ModerationRequest request) {
        Artwork artwork = getArtworkById(artworkId);
        artwork.setStatus(request.getStatus());
        artwork.setModerationComment(request.getComment());
        artwork.setUpdatedAt(LocalDateTime.now());
        return artworkRepository.save(artwork);
    }
}
