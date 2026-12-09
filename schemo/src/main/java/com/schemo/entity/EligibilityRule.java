package com.schemo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * One declarative eligibility condition for a scheme.
 *
 * Example: scheme PM-KISAN, param OCCUPATION, operator IN,
 * value "Farmer", description "Landholding farmer families".
 *
 * The eligibility engine reads these rows and evaluates them against
 * a UserProfile; no scheme condition is hardcoded in Java.
 */
@Entity
@Table(name = "eligibility_rules", indexes = {
        @Index(name = "idx_rule_scheme", columnList = "scheme_id"),
        @Index(name = "idx_rule_param", columnList = "param")
})
public class EligibilityRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scheme_id", nullable = false)
    private Scheme scheme;

    /** AGE_MIN, AGE_MAX, INCOME_MAX, GENDER, STATE, OCCUPATION, EDUCATION, SOCIAL_CATEGORY, DISABILITY, EMPLOYMENT. */
    @NotBlank
    @Size(max = 30)
    @Column(nullable = false, length = 30)
    private String param;

    /** EQ, NEQ, IN, NOT_IN, GTE, LTE, BETWEEN. */
    @NotBlank
    @Size(max = 10)
    @Column(nullable = false, length = 10)
    private String operator;

    /** Value(s), pipe-separated for IN/BETWEEN, e.g. "18|35" or "Farmer|Farm Labourer". */
    @Size(max = 500)
    @Column(nullable = false, length = 500)
    private String value;

    /** Human-readable reason shown to the user when this rule fails. */
    @Column(columnDefinition = "TEXT")
    private String description;

    public Long getId() { return id; }

    public Scheme getScheme() { return scheme; }
    public void setScheme(Scheme scheme) { this.scheme = scheme; }

    public String getParam() { return param; }
    public void setParam(String param) { this.param = param; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
