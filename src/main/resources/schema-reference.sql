-- Banking-style customer / employee / admin workflow schema.

CREATE DATABASE IF NOT EXISTS account_service_db;
USE account_service_db;

CREATE TABLE IF NOT EXISTS app_users (
    user_id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username           VARCHAR(100) NOT NULL,
    password_hash      VARCHAR(255) NOT NULL,
    email              VARCHAR(150) NOT NULL,
    phone_number       VARCHAR(30),
    full_name          VARCHAR(150) NOT NULL,
    role               VARCHAR(20)  NOT NULL,   -- CLIENT / EMPLOYEE / ADMIN
    status             VARCHAR(20)  NOT NULL,   -- ACTIVE / INACTIVE / LOCKED
    created_at         DATETIME     NOT NULL,
    updated_at         DATETIME     NOT NULL,
    last_login_at      DATETIME,
    UNIQUE KEY uq_app_users_username (username),
    UNIQUE KEY uq_app_users_email (email)
);

CREATE TABLE IF NOT EXISTS client_profiles (
    client_id          BIGINT PRIMARY KEY,
    user_id            BIGINT      NOT NULL,
    date_of_birth      DATE,
    national_id        VARCHAR(50),
    address_line1      VARCHAR(255),
    address_line2      VARCHAR(255),
    city               VARCHAR(100),
    branch_code        VARCHAR(50),
    branch_name        VARCHAR(150),
    kyc_status         VARCHAR(20) NOT NULL,   -- PENDING / VERIFIED / REJECTED
    created_by         BIGINT,
    approved_by        BIGINT,
    approved_at        DATETIME,
    created_at         DATETIME    NOT NULL,
    updated_at         DATETIME    NOT NULL,
    CONSTRAINT fk_client_profiles_user FOREIGN KEY (user_id) REFERENCES app_users (user_id),
    CONSTRAINT fk_client_profiles_created_by FOREIGN KEY (created_by) REFERENCES app_users (user_id),
    CONSTRAINT fk_client_profiles_approved_by FOREIGN KEY (approved_by) REFERENCES app_users (user_id),
    UNIQUE KEY uq_client_profiles_user (user_id),
    UNIQUE KEY uq_client_profiles_national_id (national_id)
);

CREATE TABLE IF NOT EXISTS employee_profiles (
    employee_id        BIGINT PRIMARY KEY,
    user_id            BIGINT      NOT NULL,
    employee_code      VARCHAR(50) NOT NULL,
    department         VARCHAR(100),
    job_title          VARCHAR(100),
    manager_id         BIGINT,
    is_active          BOOLEAN     NOT NULL DEFAULT TRUE,
    approved_by        BIGINT,
    approved_at        DATETIME,
    hired_at           DATETIME    NOT NULL,
    created_at         DATETIME    NOT NULL,
    updated_at         DATETIME    NOT NULL,
    CONSTRAINT fk_employee_profiles_user FOREIGN KEY (user_id) REFERENCES app_users (user_id),
    CONSTRAINT fk_employee_profiles_manager FOREIGN KEY (manager_id) REFERENCES app_users (user_id),
    UNIQUE KEY uq_employee_profiles_user (user_id),
    UNIQUE KEY uq_employee_profiles_employee_code (employee_code)
);

CREATE TABLE IF NOT EXISTS accounts (
    account_id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_id          BIGINT      NOT NULL,
    account_number     VARCHAR(34) NOT NULL,
    account_type       VARCHAR(30) NOT NULL,   -- SAVINGS / CURRENT / LOAN / WALLET
    currency_code      VARCHAR(3)  NOT NULL DEFAULT 'USD',
    available_balance  DECIMAL(18,2) NOT NULL DEFAULT 0.00,
    ledger_balance     DECIMAL(18,2) NOT NULL DEFAULT 0.00,
    status             VARCHAR(20) NOT NULL,   -- PENDING / ACTIVE / REJECTED / CLOSED
    created_by         BIGINT      NOT NULL,
    approved_by        BIGINT,
    approved_at        DATETIME,
    opened_at          DATETIME    NOT NULL,
    closed_at          DATETIME,
    remarks            VARCHAR(255),
    UNIQUE KEY uq_accounts_number (account_number),
    CONSTRAINT fk_accounts_client FOREIGN KEY (client_id) REFERENCES client_profiles (client_id),
    CONSTRAINT fk_accounts_created_by FOREIGN KEY (created_by) REFERENCES app_users (user_id),
    CONSTRAINT fk_accounts_approved_by FOREIGN KEY (approved_by) REFERENCES app_users (user_id)
);

CREATE INDEX idx_accounts_client_id ON accounts (client_id);
CREATE INDEX idx_accounts_status ON accounts (status);

CREATE TABLE IF NOT EXISTS transaction_requests (
    transaction_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_reference   VARCHAR(64) NOT NULL,
    transaction_type    VARCHAR(20) NOT NULL,   -- DEPOSIT / WITHDRAWAL / TRANSFER
    from_account_id     BIGINT,
    to_account_id       BIGINT,
    amount              DECIMAL(18,2) NOT NULL,
    currency_code       VARCHAR(3) NOT NULL DEFAULT 'USD',
    client_id           BIGINT NOT NULL,
    requested_by        BIGINT NOT NULL,
    status              VARCHAR(20) NOT NULL,   -- PENDING_EMPLOYEE / PENDING_ADMIN / APPROVED / REJECTED / COMPLETED
    employee_verified_by BIGINT,
    employee_verified_at DATETIME,
    admin_approved_by   BIGINT,
    admin_approved_at   DATETIME,
    rejection_reason    VARCHAR(255),
    created_at          DATETIME NOT NULL,
    updated_at          DATETIME NOT NULL,
    executed_at         DATETIME,
    CONSTRAINT fk_transaction_requests_from_account FOREIGN KEY (from_account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_transaction_requests_to_account FOREIGN KEY (to_account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_transaction_requests_client FOREIGN KEY (client_id) REFERENCES client_profiles (client_id),
    CONSTRAINT fk_transaction_requests_requested_by FOREIGN KEY (requested_by) REFERENCES app_users (user_id),
    CONSTRAINT fk_transaction_requests_employee_verified_by FOREIGN KEY (employee_verified_by) REFERENCES app_users (user_id),
    CONSTRAINT fk_transaction_requests_admin_approved_by FOREIGN KEY (admin_approved_by) REFERENCES app_users (user_id),
    UNIQUE KEY uq_transaction_requests_reference (request_reference)
);

CREATE INDEX idx_transaction_requests_client_id ON transaction_requests (client_id);
CREATE INDEX idx_transaction_requests_status ON transaction_requests (status);
CREATE INDEX idx_transaction_requests_type ON transaction_requests (transaction_type);

CREATE TABLE IF NOT EXISTS transaction_approvals (
    approval_id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id     BIGINT NOT NULL,
    approved_by        BIGINT NOT NULL,
    approval_level     VARCHAR(20) NOT NULL,   -- EMPLOYEE / ADMIN
    decision           VARCHAR(20) NOT NULL,   -- APPROVED / REJECTED
    remarks            VARCHAR(255),
    approved_at        DATETIME NOT NULL,
    CONSTRAINT fk_transaction_approvals_transaction FOREIGN KEY (transaction_id) REFERENCES transaction_requests (transaction_id),
    CONSTRAINT fk_transaction_approvals_approved_by FOREIGN KEY (approved_by) REFERENCES app_users (user_id)
);

CREATE INDEX idx_transaction_approvals_transaction_id ON transaction_approvals (transaction_id);

CREATE TABLE IF NOT EXISTS account_audit_log (
    audit_id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_type        VARCHAR(50) NOT NULL,   -- ACCOUNT / TRANSACTION / USER
    entity_id          BIGINT      NOT NULL,
    action_type        VARCHAR(50) NOT NULL,   -- CREATED / VERIFIED / APPROVED / REJECTED / UPDATED / LOGIN
    performed_by       BIGINT,
    previous_value     JSON,
    new_value          JSON,
    remarks            VARCHAR(255),
    created_at         DATETIME    NOT NULL,
    CONSTRAINT fk_account_audit_log_performed_by FOREIGN KEY (performed_by) REFERENCES app_users (user_id)
);

CREATE INDEX idx_account_audit_log_entity ON account_audit_log (entity_type, entity_id);
CREATE INDEX idx_account_audit_log_created_at ON account_audit_log (created_at);

CREATE TABLE IF NOT EXISTS branches (
    branch_code VARCHAR(20) PRIMARY KEY,
    branch_name VARCHAR(100) NOT NULL
);

INSERT INTO app_users (username, password_hash, email, phone_number, full_name, role, status, created_at, updated_at)
VALUES
    ('admin1', '$2a$10$replace-with-real-hash', 'admin1@example.com', '0000000000', 'System Admin', 'ADMIN', 'ACTIVE', NOW(), NOW()),
    ('employee1', '$2a$10$replace-with-real-hash', 'employee1@example.com', '0000000001', 'Branch Employee', 'EMPLOYEE', 'ACTIVE', NOW(), NOW()),
    ('client1', '$2a$10$replace-with-real-hash', 'client1@example.com', '0000000002', 'Sample Client', 'CLIENT', 'ACTIVE', NOW(), NOW())
ON DUPLICATE KEY UPDATE
    password_hash = VALUES(password_hash),
    full_name = VALUES(full_name),
    role = VALUES(role),
    status = VALUES(status),
    updated_at = NOW();

INSERT INTO employee_profiles (employee_id, user_id, employee_code, department, job_title, manager_id, is_active, hired_at, created_at, updated_at)
SELECT 1, user_id, 'EMP-0001', 'Operations', 'Branch Employee', NULL, TRUE, NOW(), NOW(), NOW()
FROM app_users
WHERE username = 'employee1'
ON DUPLICATE KEY UPDATE
    department = VALUES(department),
    job_title = VALUES(job_title),
    is_active = VALUES(is_active),
    updated_at = NOW();

INSERT INTO client_profiles (client_id, user_id, date_of_birth, national_id, address_line1, address_line2, city, branch_code, branch_name, kyc_status, created_by, approved_by, approved_at, created_at, updated_at)
SELECT 1, user_id, NULL, 'NID-0001', '123 Sample Street', NULL, 'Sample City', 'BR-001', 'Main Branch', 'VERIFIED', NULL, NULL, NULL, NOW(), NOW()
FROM app_users
WHERE username = 'client1'
ON DUPLICATE KEY UPDATE
    kyc_status = VALUES(kyc_status),
    branch_code = VALUES(branch_code),
    branch_name = VALUES(branch_name),
    updated_at = NOW();

INSERT INTO branches (branch_code, branch_name) VALUES
    ('KHI-HO',   'Karachi - Head Office'),
    ('KHI-MAIN', 'Karachi - Main'),
    ('LHR-MAIN', 'Lahore - Main'),
    ('ISB-MAIN', 'Islamabad - Main');
