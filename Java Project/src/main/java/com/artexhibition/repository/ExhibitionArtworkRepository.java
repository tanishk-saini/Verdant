package com.artexhibition.repository;

import com.artexhibition.model.Artwork;
import com.artexhibition.model.Exhibition;
import com.artexhibition.model.ExhibitionArtwork;
import com.artexhibition.model.SubmissionStatus;
import com.artexhibition.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExhibitionArtworkRepository extends JpaRepository<ExhibitionArtwork, Long> {
    List<ExhibitionArtwork> findByExhibitionOrderBySubmissionDateDesc(Exhibition exhibition);
    List<ExhibitionArtwork> findByExhibitionAndStatus(Exhibition exhibition, SubmissionStatus status);
    List<ExhibitionArtwork> findBySubmittedByOrderBySubmissionDateDesc(User submittedBy);
    Optional<ExhibitionArtwork> findByExhibitionAndArtwork(Exhibition exhibition, Artwork artwork);
    boolean existsByExhibitionAndArtwork(Exhibition exhibition, Artwork artwork);
    long countByStatus(SubmissionStatus status);

    @Query("SELECT ea FROM ExhibitionArtwork ea WHERE ea.status = 'PENDING' ORDER BY ea.submissionDate ASC")
    List<ExhibitionArtwork> findPendingSubmissions();
}
