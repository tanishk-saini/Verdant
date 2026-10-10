package com.artexhibition.repository;

import com.artexhibition.model.Exhibition;
import com.artexhibition.model.ExhibitionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExhibitionRepository extends JpaRepository<Exhibition, Long> {
    List<Exhibition> findByStatusOrderByStartDateDesc(ExhibitionStatus status);
    List<Exhibition> findAllByOrderByStartDateDesc();
    long countByStatus(ExhibitionStatus status);

    @Query("SELECT e FROM Exhibition e WHERE " +
           "(:status IS NULL OR e.status = :status) AND " +
           "(:query IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(e.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Exhibition> searchExhibitions(@Param("query") String query, @Param("status") ExhibitionStatus status, Pageable pageable);

    @Query("SELECT e FROM Exhibition e WHERE e.status = 'ACTIVE' AND e.endDate < :now")
    List<Exhibition> findExpiredActiveExhibitions(@Param("now") LocalDateTime now);

    @Query("SELECT e FROM Exhibition e WHERE e.status = 'UPCOMING' AND e.startDate <= :now AND e.endDate >= :now")
    List<Exhibition> findReadyToActivateExhibitions(@Param("now") LocalDateTime now);
}
