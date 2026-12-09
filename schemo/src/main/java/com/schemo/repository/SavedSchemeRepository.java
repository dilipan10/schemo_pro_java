package com.schemo.repository;

import com.schemo.entity.SavedScheme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Data access for per-user saved schemes. */
@Repository
public interface SavedSchemeRepository extends JpaRepository<SavedScheme, Long> {

    Optional<SavedScheme> findByUserIdAndSchemeId(Long userId, Long schemeId);

    boolean existsByUserIdAndSchemeId(Long userId, Long schemeId);

    long countByUserId(Long userId);

    void deleteByUserId(Long userId);

    @Query("select s from SavedScheme s join fetch s.scheme where s.user.id = :userId order by s.savedAt desc")
    List<SavedScheme> findByUserIdWithScheme(@Param("userId") Long userId);
}
