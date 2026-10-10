package com.artexhibition.service;

import com.artexhibition.exception.BadRequestException;
import com.artexhibition.exception.ResourceNotFoundException;
import com.artexhibition.model.Artwork;
import com.artexhibition.model.User;
import com.artexhibition.model.Wishlist;
import com.artexhibition.repository.ArtworkRepository;
import com.artexhibition.repository.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ArtworkRepository artworkRepository;

    public WishlistService(WishlistRepository wishlistRepository, ArtworkRepository artworkRepository) {
        this.wishlistRepository = wishlistRepository;
        this.artworkRepository = artworkRepository;
    }

    public List<Wishlist> getUserWishlist(User user) {
        return wishlistRepository.findByUserOrderByAddedAtDesc(user);
    }

    @Transactional
    public Wishlist addToWishlist(User user, Long artworkId) {
        Artwork artwork = artworkRepository.findById(artworkId)
                .orElseThrow(() -> new ResourceNotFoundException("Artwork not found with id: " + artworkId));

        if (wishlistRepository.existsByUserAndArtwork(user, artwork)) {
            throw new BadRequestException("Artwork is already in your wishlist.");
        }

        Wishlist wishlist = new Wishlist(user, artwork);
        return wishlistRepository.save(wishlist);
    }

    @Transactional
    public void removeFromWishlist(User user, Long artworkId) {
        Artwork artwork = artworkRepository.findById(artworkId)
                .orElseThrow(() -> new ResourceNotFoundException("Artwork not found with id: " + artworkId));

        wishlistRepository.findByUserAndArtwork(user, artwork)
                .ifPresent(wishlistRepository::delete);
    }

    public boolean isInWishlist(User user, Long artworkId) {
        if (user == null) return false;
        Artwork artwork = artworkRepository.findById(artworkId).orElse(null);
        if (artwork == null) return false;
        return wishlistRepository.existsByUserAndArtwork(user, artwork);
    }
}
