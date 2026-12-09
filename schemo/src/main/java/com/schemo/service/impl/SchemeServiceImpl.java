package com.schemo.service.impl;

import com.schemo.dto.SchemeRequest;
import com.schemo.entity.EligibilityRule;
import com.schemo.entity.Scheme;
import com.schemo.exception.ResourceNotFoundException;
import com.schemo.repository.EligibilityRuleRepository;
import com.schemo.repository.SchemeRepository;
import com.schemo.service.SchemeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Scheme CRUD. Eligibility rules are replaced wholesale on update so
 * the rule set in the DB always mirrors what the admin submitted.
 */
@Service
public class SchemeServiceImpl implements SchemeService {

    private final SchemeRepository schemeRepository;
    private final EligibilityRuleRepository ruleRepository;

    public SchemeServiceImpl(SchemeRepository schemeRepository, EligibilityRuleRepository ruleRepository) {
        this.schemeRepository = schemeRepository;
        this.ruleRepository = ruleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Scheme> findAll() {
        return schemeRepository.findAllActiveWithRules();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Scheme> findByCategory(String category) {
        List<Scheme> all = schemeRepository.findByCategoryIgnoreCase(category);
        all.forEach(s -> s.getEligibilityRules().size());
        return all;
    }

    @Override
    @Transactional(readOnly = true)
    public Scheme findById(Long id) {
        return schemeRepository.findByIdWithRules(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scheme not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Scheme findByCode(String code) {
        return schemeRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Scheme not found: " + code));
    }

    @Override
    @Transactional
    public Scheme create(SchemeRequest r) {
        if (schemeRepository.findByCode(r.code()).isPresent()) {
            throw new IllegalStateException("A scheme with code " + r.code() + " already exists.");
        }
        Scheme scheme = new Scheme();
        applyFields(scheme, r);
        scheme = schemeRepository.save(scheme);
        addRules(scheme, r);
        return scheme;
    }

    @Override
    @Transactional
    public Scheme update(Long id, SchemeRequest r) {
        Scheme scheme = schemeRepository.findByIdWithRules(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scheme not found: " + id));

        schemeRepository.findByCode(r.code())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> { throw new IllegalStateException("Code " + r.code() + " is used by another scheme."); });

        applyFields(scheme, r);
        ruleRepository.deleteBySchemeId(id);
        scheme.getEligibilityRules().clear();
        addRules(scheme, r);
        return schemeRepository.save(scheme);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!schemeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Scheme not found: " + id);
        }
        schemeRepository.deleteById(id);
    }

    // ---------- helpers ----------

    private void applyFields(Scheme s, SchemeRequest r) {
        s.setCode(r.code());
        s.setName(r.name());
        s.setDescription(r.description());
        s.setDepartment(r.department());
        s.setCategory(r.category());
        s.setSchemeType(r.schemeType());
        s.setBenefits(r.benefits());
        s.setRequiredDocuments(r.requiredDocuments());
        s.setApplicationProcedure(r.applicationProcedure());
        s.setOfficialUrl(r.officialUrl());
        s.setInfoSource(r.infoSource());
        s.setLastVerifiedDate(r.lastVerifiedDate());
        s.setVerified(Boolean.TRUE.equals(r.verified()));
        s.setActive(r.active() == null || r.active());
    }

    private void addRules(Scheme scheme, SchemeRequest r) {
        if (r.rules() == null) return;
        for (SchemeRequest.RuleRequest rr : r.rules()) {
            if (!SchemeRequest.RuleRequest.PARAMS.contains(rr.param())
                    || !SchemeRequest.RuleRequest.OPERATORS.contains(rr.operator())) {
                throw new IllegalStateException("Invalid rule param/operator: " + rr.param() + "/" + rr.operator());
            }
            EligibilityRule rule = new EligibilityRule();
            rule.setScheme(scheme);
            rule.setParam(rr.param());
            rule.setOperator(rr.operator());
            rule.setValue(rr.value());
            rule.setDescription(rr.description());
            scheme.addEligibilityRule(rule);
        }
    }
}
