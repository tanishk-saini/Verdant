package com.artexhibition.repository;

import com.artexhibition.model.Artwork;
import com.artexhibition.model.User;
import com.artexhibition.model.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    List<Wishlist> findByUserOrderByAddedAtDesc(User user);
    Optional<Wishlist> findByUserAndArtwork(User user, Artwork artwork);
    boolean existsByUserAndArtwork(User user, Artwork artwork);
    void deleteByUserAndArtwork(User user, Artwork artwork);
    long countByArtwork(Artwork artwork);
}
