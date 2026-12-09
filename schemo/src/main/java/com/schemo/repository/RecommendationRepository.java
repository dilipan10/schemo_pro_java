package com.schemo.repository;

import com.schemo.entity.EligibilityStatus;
import com.schemo.entity.Recommendation;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Data access for persisted eligibility results. */
@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    List<Recommendation> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Recommendation> findByUserIdAndStatus(Long userId, EligibilityStatus status);

    List<Recommendation> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, EligibilityStatus status, Pageable pageable);

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, EligibilityStatus status);

    void deleteByUserId(Long userId);

    @Query("select r from Recommendation r join fetch r.scheme where r.user.id = :userId")
    List<Recommendation> findByUserIdWithScheme(@Param("userId") Long userId);
}
