package com.schemo.repository;

import com.schemo.entity.Scheme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Data access for government schemes. */
@Repository
public interface SchemeRepository extends JpaRepository<Scheme, Long> {

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "eligibilityRules")
    Optional<Scheme> findByCode(String code);

    List<Scheme> findByCategoryIgnoreCase(String category);

    List<Scheme> findBySchemeTypeIgnoreCase(String schemeType);

    List<Scheme> findByActiveTrue();

    long countByActiveTrue();

    /** Fetch a scheme together with its eligibility rules in one query. */
    @Query("select distinct s from Scheme s left join fetch s.eligibilityRules where s.id = :id")
    Optional<Scheme> findByIdWithRules(@Param("id") Long id);

    /** All active schemes with their rules, used by the recommendation run. */
    @Query("select distinct s from Scheme s left join fetch s.eligibilityRules where s.active = true")
    List<Scheme> findAllActiveWithRules();
}
