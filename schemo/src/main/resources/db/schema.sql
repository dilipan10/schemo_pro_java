-- ============================================================
-- SCHEMO - MySQL 8 schema (MySQL Workbench compatible)
-- Run as a user with CREATE privileges, e.g. root.
-- ============================================================

CREATE DATABASE IF NOT EXISTS schemo_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'schemo_user'@'localhost'
    IDENTIFIED BY 'schemo_pass';
GRANT ALL PRIVILEGES ON schemo_db.* TO 'schemo_user'@'localhost';
FLUSH PRIVILEGES;

USE schemo_db;

-- ------------------------------------------------------------
-- users
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL,
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- user_profiles
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_profiles (
    id                      BIGINT       NOT NULL AUTO_INCREMENT,
    user_id                 BIGINT       NOT NULL,
    full_name               VARCHAR(100) NOT NULL,
    age                     INT          NOT NULL,
    gender                  VARCHAR(10)  NULL,
    state                   VARCHAR(60)  NULL,
    district                VARCHAR(60)  NULL,
    annual_family_income    BIGINT       NULL,
    occupation              VARCHAR(80)  NULL,
    education_qualification VARCHAR(100) NULL,
    employment_status       VARCHAR(60)  NULL,
    social_category         VARCHAR(10)  NULL,
    has_disability          TINYINT(1)   NULL,
    disability_details      VARCHAR(200) NULL,
    profile_completion      INT          NOT NULL DEFAULT 0,
    created_at              DATETIME(6)  NOT NULL,
    updated_at              DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_profile_user (user_id),
    KEY idx_profile_state (state),
    CONSTRAINT fk_profile_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- schemes
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS schemes (
    id                    BIGINT        NOT NULL AUTO_INCREMENT,
    code                  VARCHAR(40)   NOT NULL,
    name                  VARCHAR(200)  NOT NULL,
    description           TEXT          NOT NULL,
    department            VARCHAR(150)  NULL,
    category              VARCHAR(40)   NOT NULL,
    scheme_type           VARCHAR(10)   NOT NULL,
    benefits              TEXT          NULL,
    required_documents    TEXT          NULL,
    application_procedure TEXT          NULL,
    official_url           VARCHAR(500)  NULL,
    info_source           VARCHAR(300)  NULL,
    last_verified_date    DATE          NULL,
    verified              TINYINT(1)    NOT NULL DEFAULT 0,
    active                TINYINT(1)    NOT NULL DEFAULT 1,
    created_at            DATETIME(6)   NOT NULL,
    updated_at            DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_scheme_code (code),
    KEY idx_scheme_category (category),
    KEY idx_scheme_type (scheme_type)
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- eligibility_rules
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS eligibility_rules (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    scheme_id   BIGINT       NOT NULL,
    param       VARCHAR(30)  NOT NULL,
    operator    VARCHAR(10)  NOT NULL,
    value       VARCHAR(500) NOT NULL,
    description TEXT         NULL,
    PRIMARY KEY (id),
    KEY idx_rule_scheme (scheme_id),
    KEY idx_rule_param (param),
    CONSTRAINT fk_rule_scheme FOREIGN KEY (scheme_id)
        REFERENCES schemes (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- recommendations
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS recommendations (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    BIGINT      NOT NULL,
    scheme_id  BIGINT      NOT NULL,
    status     VARCHAR(30) NOT NULL,
    reasons    JSON        NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_rec_user (user_id),
    KEY idx_rec_scheme (scheme_id),
    KEY idx_rec_created (created_at),
    CONSTRAINT fk_rec_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_rec_scheme FOREIGN KEY (scheme_id)
        REFERENCES schemes (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- saved_schemes
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS saved_schemes (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    user_id   BIGINT      NOT NULL,
    scheme_id BIGINT      NOT NULL,
    saved_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_saved_user_scheme (user_id, scheme_id),
    CONSTRAINT fk_saved_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_saved_scheme FOREIGN KEY (scheme_id)
        REFERENCES schemes (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- user_responses
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_responses (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    BIGINT      NOT NULL,
    question   TEXT        NOT NULL,
    answer     TEXT        NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_response_user (user_id),
    KEY idx_response_created (created_at),
    CONSTRAINT fk_response_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;
