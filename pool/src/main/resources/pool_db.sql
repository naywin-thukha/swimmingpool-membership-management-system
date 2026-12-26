CREATE DATABASE IF NOT EXISTS pool_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE pool_db;


-- ============================================
-- 1. MEMBERS
-- ============================================

CREATE TABLE members (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    full_name VARCHAR(100) NOT NULL,

    phone VARCHAR(25) NOT NULL,

    card_uid VARCHAR(32) NOT NULL UNIQUE,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_members_phone (phone),

    INDEX idx_members_name (full_name)

) ENGINE=InnoDB;


-- ============================================
-- 2. MEMBERSHIPS
-- ============================================

CREATE TABLE memberships (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    member_id BIGINT NOT NULL,

    start_date DATE NOT NULL,

    end_date DATE NOT NULL,

    visits_allowed INT NOT NULL DEFAULT 30,

    price DECIMAL(10,2) NOT NULL,

    is_renewal BOOLEAN NOT NULL DEFAULT FALSE,

    created_at DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_memberships_member
        FOREIGN KEY (member_id)
        REFERENCES members(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT chk_membership_dates
        CHECK (end_date > start_date),

    CONSTRAINT chk_visits_allowed
        CHECK (visits_allowed > 0),

    CONSTRAINT chk_membership_price
        CHECK (price >= 0),

    INDEX idx_membership_member_dates
        (member_id, start_date, end_date),

    INDEX idx_memberships_end_date
        (end_date),

    INDEX idx_memberships_created_at
        (created_at)

) ENGINE=InnoDB;


-- ============================================
-- 3. VISITS
-- ============================================

CREATE TABLE visits (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    membership_id BIGINT NOT NULL,

    tap_id CHAR(36) NOT NULL UNIQUE,

    check_in_time DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_visits_membership
        FOREIGN KEY (membership_id)
        REFERENCES memberships(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    INDEX idx_visits_membership_time
        (membership_id, check_in_time),

    INDEX idx_visits_time
        (check_in_time)

) ENGINE=InnoDB;


-- ============================================
-- 4. PAYMENTS
-- ============================================

CREATE TABLE payments (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    membership_id BIGINT NOT NULL,

    amount DECIMAL(10,2) NOT NULL,

    payment_method VARCHAR(20) NOT NULL,

    paid_at DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_payments_membership
        FOREIGN KEY (membership_id)
        REFERENCES memberships(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT chk_payment_amount
        CHECK (amount > 0),

    INDEX idx_payments_paid_at
        (paid_at)

) ENGINE=InnoDB;