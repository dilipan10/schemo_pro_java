package com.schemo.repository;

import com.schemo.entity.EligibilityRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Data access for declarative eligibility conditions. */
@Repository
public interface EligibilityRuleRepository extends JpaRepository<EligibilityRule, Long> {

    List<EligibilityRule> findBySchemeId(Long schemeId);

    void deleteBySchemeId(Long schemeId);
}
