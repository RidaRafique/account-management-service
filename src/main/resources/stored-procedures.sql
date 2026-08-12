-- Stored procedures for account_service_db.
--
-- Run this file directly against MySQL (e.g. `mysql -u root -p account_service_db
-- < stored-procedures.sql`) — it is NOT executed automatically by the app on startup.
-- If you change a procedure here, re-run this file to update it in the database;
-- Quarkus/Hibernate do not manage or version these.
--
-- Naming convention: sp_<table>_<operation>

USE account_service_db;

-- app_users

DROP PROCEDURE IF EXISTS sp_app_user_find_by_id;
DROP PROCEDURE IF EXISTS sp_app_user_find_by_username;
DROP PROCEDURE IF EXISTS sp_app_user_find_by_role_status;
DROP PROCEDURE IF EXISTS sp_app_user_exists_by_role;
DROP PROCEDURE IF EXISTS sp_app_user_exists_by_username_or_email;
DROP PROCEDURE IF EXISTS sp_app_user_count_by_role_status;
DROP PROCEDURE IF EXISTS sp_app_user_insert;
DROP PROCEDURE IF EXISTS sp_app_user_update;

DELIMITER $$

CREATE PROCEDURE sp_app_user_find_by_id(IN p_user_id BIGINT)
BEGIN
    SELECT * FROM app_users WHERE user_id = p_user_id;
END$$

CREATE PROCEDURE sp_app_user_find_by_username(IN p_username VARCHAR(100))
BEGIN
    SELECT * FROM app_users WHERE username = p_username;
END$$

CREATE PROCEDURE sp_app_user_find_by_role_status(IN p_role VARCHAR(20), IN p_status VARCHAR(20))
BEGIN
    SELECT * FROM app_users WHERE role = p_role AND status = p_status;
END$$

CREATE PROCEDURE sp_app_user_exists_by_role(IN p_role VARCHAR(20), OUT p_result TINYINT(1))
BEGIN
    SELECT COUNT(*) > 0 INTO p_result FROM app_users WHERE role = p_role;
END$$

CREATE PROCEDURE sp_app_user_exists_by_username_or_email(
    IN p_username VARCHAR(100), IN p_email VARCHAR(150), OUT p_result TINYINT(1))
BEGIN
    SELECT COUNT(*) > 0 INTO p_result FROM app_users
    WHERE LOWER(username) = LOWER(p_username) OR LOWER(email) = LOWER(p_email);
END$$

CREATE PROCEDURE sp_app_user_count_by_role_status(
    IN p_role VARCHAR(20), IN p_status VARCHAR(20), OUT p_count BIGINT)
BEGIN
    SELECT COUNT(*) INTO p_count FROM app_users WHERE role = p_role AND status = p_status;
END$$

CREATE PROCEDURE sp_app_user_insert(
    IN p_username VARCHAR(100), IN p_password_hash VARCHAR(255), IN p_email VARCHAR(150),
    IN p_phone_number VARCHAR(30), IN p_full_name VARCHAR(150), IN p_role VARCHAR(20),
    IN p_status VARCHAR(20), IN p_created_at DATETIME, IN p_updated_at DATETIME,
    IN p_last_login_at DATETIME, OUT p_user_id BIGINT)
BEGIN
    INSERT INTO app_users
        (username, password_hash, email, phone_number, full_name, role, status,
         created_at, updated_at, last_login_at)
    VALUES
        (p_username, p_password_hash, p_email, p_phone_number, p_full_name, p_role, p_status,
         p_created_at, p_updated_at, p_last_login_at);
    SET p_user_id = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_app_user_update(
    IN p_user_id BIGINT, IN p_username VARCHAR(100), IN p_password_hash VARCHAR(255),
    IN p_email VARCHAR(150), IN p_phone_number VARCHAR(30), IN p_full_name VARCHAR(150),
    IN p_role VARCHAR(20), IN p_status VARCHAR(20), IN p_created_at DATETIME,
    IN p_updated_at DATETIME, IN p_last_login_at DATETIME)
BEGIN
    UPDATE app_users
    SET username = p_username, password_hash = p_password_hash, email = p_email,
        phone_number = p_phone_number, full_name = p_full_name, role = p_role,
        status = p_status, created_at = p_created_at, updated_at = p_updated_at,
        last_login_at = p_last_login_at
    WHERE user_id = p_user_id;
END$$

DELIMITER ;

-- client_profiles

DROP PROCEDURE IF EXISTS sp_client_profile_find_by_id;
DROP PROCEDURE IF EXISTS sp_client_profile_find_by_kyc_status;
DROP PROCEDURE IF EXISTS sp_client_profile_find_all_ordered;
DROP PROCEDURE IF EXISTS sp_client_profile_count_by_kyc_status;
DROP PROCEDURE IF EXISTS sp_client_profile_exists;
DROP PROCEDURE IF EXISTS sp_client_profile_insert;
DROP PROCEDURE IF EXISTS sp_client_profile_update;

DELIMITER $$

CREATE PROCEDURE sp_client_profile_find_by_id(IN p_client_id BIGINT)
BEGIN
    SELECT * FROM client_profiles WHERE client_id = p_client_id;
END$$

CREATE PROCEDURE sp_client_profile_find_by_kyc_status(IN p_kyc_status VARCHAR(20))
BEGIN
    SELECT * FROM client_profiles WHERE kyc_status = p_kyc_status;
END$$

CREATE PROCEDURE sp_client_profile_find_all_ordered()
BEGIN
    SELECT * FROM client_profiles ORDER BY created_at DESC;
END$$

CREATE PROCEDURE sp_client_profile_count_by_kyc_status(IN p_kyc_status VARCHAR(20), OUT p_count BIGINT)
BEGIN
    SELECT COUNT(*) INTO p_count FROM client_profiles WHERE kyc_status = p_kyc_status;
END$$

CREATE PROCEDURE sp_client_profile_exists(IN p_client_id BIGINT, OUT p_result TINYINT(1))
BEGIN
    SELECT COUNT(*) > 0 INTO p_result FROM client_profiles WHERE client_id = p_client_id;
END$$

CREATE PROCEDURE sp_client_profile_insert(
    IN p_client_id BIGINT, IN p_user_id BIGINT, IN p_date_of_birth DATE,
    IN p_national_id VARCHAR(50), IN p_address_line1 VARCHAR(255), IN p_address_line2 VARCHAR(255),
    IN p_city VARCHAR(100), IN p_branch_code VARCHAR(50), IN p_branch_name VARCHAR(150),
    IN p_kyc_status VARCHAR(20), IN p_created_by BIGINT, IN p_approved_by BIGINT,
    IN p_approved_at DATETIME, IN p_created_at DATETIME, IN p_updated_at DATETIME)
BEGIN
    INSERT INTO client_profiles
        (client_id, user_id, date_of_birth, national_id, address_line1, address_line2, city,
         branch_code, branch_name, kyc_status, created_by, approved_by, approved_at,
         created_at, updated_at)
    VALUES
        (p_client_id, p_user_id, p_date_of_birth, p_national_id, p_address_line1, p_address_line2,
         p_city, p_branch_code, p_branch_name, p_kyc_status, p_created_by, p_approved_by,
         p_approved_at, p_created_at, p_updated_at);
END$$

CREATE PROCEDURE sp_client_profile_update(
    IN p_client_id BIGINT, IN p_user_id BIGINT, IN p_date_of_birth DATE,
    IN p_national_id VARCHAR(50), IN p_address_line1 VARCHAR(255), IN p_address_line2 VARCHAR(255),
    IN p_city VARCHAR(100), IN p_branch_code VARCHAR(50), IN p_branch_name VARCHAR(150),
    IN p_kyc_status VARCHAR(20), IN p_created_by BIGINT, IN p_approved_by BIGINT,
    IN p_approved_at DATETIME, IN p_created_at DATETIME, IN p_updated_at DATETIME)
BEGIN
    UPDATE client_profiles
    SET user_id = p_user_id, date_of_birth = p_date_of_birth, national_id = p_national_id,
        address_line1 = p_address_line1, address_line2 = p_address_line2, city = p_city,
        branch_code = p_branch_code, branch_name = p_branch_name, kyc_status = p_kyc_status,
        created_by = p_created_by, approved_by = p_approved_by, approved_at = p_approved_at,
        created_at = p_created_at, updated_at = p_updated_at
    WHERE client_id = p_client_id;
END$$

DELIMITER ;

-- employee_profiles

DROP PROCEDURE IF EXISTS sp_employee_profile_find_by_id;
DROP PROCEDURE IF EXISTS sp_employee_profile_find_all_ordered;
DROP PROCEDURE IF EXISTS sp_employee_profile_exists;
DROP PROCEDURE IF EXISTS sp_employee_profile_insert;
DROP PROCEDURE IF EXISTS sp_employee_profile_update;

DELIMITER $$

CREATE PROCEDURE sp_employee_profile_find_by_id(IN p_employee_id BIGINT)
BEGIN
    SELECT * FROM employee_profiles WHERE employee_id = p_employee_id;
END$$

CREATE PROCEDURE sp_employee_profile_find_all_ordered()
BEGIN
    SELECT * FROM employee_profiles ORDER BY created_at DESC;
END$$

CREATE PROCEDURE sp_employee_profile_exists(IN p_employee_id BIGINT, OUT p_result TINYINT(1))
BEGIN
    SELECT COUNT(*) > 0 INTO p_result FROM employee_profiles WHERE employee_id = p_employee_id;
END$$

CREATE PROCEDURE sp_employee_profile_insert(
    IN p_employee_id BIGINT, IN p_user_id BIGINT, IN p_employee_code VARCHAR(50),
    IN p_department VARCHAR(100), IN p_job_title VARCHAR(100), IN p_manager_id BIGINT,
    IN p_is_active BOOLEAN, IN p_approved_by BIGINT, IN p_approved_at DATETIME,
    IN p_hired_at DATETIME, IN p_created_at DATETIME, IN p_updated_at DATETIME)
BEGIN
    INSERT INTO employee_profiles
        (employee_id, user_id, employee_code, department, job_title, manager_id, is_active,
         approved_by, approved_at, hired_at, created_at, updated_at)
    VALUES
        (p_employee_id, p_user_id, p_employee_code, p_department, p_job_title, p_manager_id,
         p_is_active, p_approved_by, p_approved_at, p_hired_at, p_created_at, p_updated_at);
END$$

CREATE PROCEDURE sp_employee_profile_update(
    IN p_employee_id BIGINT, IN p_user_id BIGINT, IN p_employee_code VARCHAR(50),
    IN p_department VARCHAR(100), IN p_job_title VARCHAR(100), IN p_manager_id BIGINT,
    IN p_is_active BOOLEAN, IN p_approved_by BIGINT, IN p_approved_at DATETIME,
    IN p_hired_at DATETIME, IN p_created_at DATETIME, IN p_updated_at DATETIME)
BEGIN
    UPDATE employee_profiles
    SET user_id = p_user_id, employee_code = p_employee_code, department = p_department,
        job_title = p_job_title, manager_id = p_manager_id,
        is_active = p_is_active,
        approved_by = p_approved_by, approved_at = p_approved_at, hired_at = p_hired_at,
        created_at = p_created_at, updated_at = p_updated_at
    WHERE employee_id = p_employee_id;
END$$

DELIMITER ;

-- accounts

DROP PROCEDURE IF EXISTS sp_account_find_by_id;
DROP PROCEDURE IF EXISTS sp_account_find_by_account_number;
DROP PROCEDURE IF EXISTS sp_account_find_by_client_id;
DROP PROCEDURE IF EXISTS sp_account_find_by_status;
DROP PROCEDURE IF EXISTS sp_account_find_by_client_id_and_status;
DROP PROCEDURE IF EXISTS sp_account_deactivate_active_by_client;
DROP PROCEDURE IF EXISTS sp_account_count_by_status;
DROP PROCEDURE IF EXISTS sp_account_count_excluding_statuses;
DROP PROCEDURE IF EXISTS sp_account_insert;
DROP PROCEDURE IF EXISTS sp_account_update;

DELIMITER $$

CREATE PROCEDURE sp_account_find_by_id(IN p_account_id BIGINT)
BEGIN
    SELECT * FROM accounts WHERE account_id = p_account_id;
END$$

CREATE PROCEDURE sp_account_find_by_account_number(IN p_account_number VARCHAR(34))
BEGIN
    SELECT * FROM accounts WHERE account_number = p_account_number;
END$$

CREATE PROCEDURE sp_account_find_by_client_id(IN p_client_id BIGINT)
BEGIN
    SELECT * FROM accounts WHERE client_id = p_client_id;
END$$

CREATE PROCEDURE sp_account_find_by_status(IN p_status VARCHAR(20))
BEGIN
    SELECT * FROM accounts WHERE status = p_status;
END$$

CREATE PROCEDURE sp_account_find_by_client_id_and_status(IN p_client_id BIGINT, IN p_status VARCHAR(20))
BEGIN
    SELECT * FROM accounts WHERE client_id = p_client_id AND status = p_status;
END$$

CREATE PROCEDURE sp_account_deactivate_active_by_client(IN p_client_id BIGINT)
BEGIN
    UPDATE accounts SET status = 'INACTIVE' WHERE client_id = p_client_id AND status = 'ACTIVE';
END$$

CREATE PROCEDURE sp_account_count_by_status(IN p_status VARCHAR(20), OUT p_count BIGINT)
BEGIN
    SELECT COUNT(*) INTO p_count FROM accounts WHERE status = p_status;
END$$

CREATE PROCEDURE sp_account_count_excluding_statuses(
    IN p_status1 VARCHAR(20), IN p_status2 VARCHAR(20), OUT p_count BIGINT)
BEGIN
    SELECT COUNT(*) INTO p_count FROM accounts WHERE status != p_status1 AND status != p_status2;
END$$

CREATE PROCEDURE sp_account_insert(
    IN p_client_id BIGINT, IN p_account_number VARCHAR(34), IN p_account_type VARCHAR(30),
    IN p_currency_code VARCHAR(3), IN p_available_balance DECIMAL(18,2),
    IN p_ledger_balance DECIMAL(18,2), IN p_status VARCHAR(20), IN p_created_by BIGINT,
    IN p_approved_by BIGINT, IN p_approved_at DATETIME, IN p_opened_at DATETIME,
    IN p_closed_at DATETIME, IN p_remarks VARCHAR(255), OUT p_account_id BIGINT)
BEGIN
    INSERT INTO accounts
        (client_id, account_number, account_type, currency_code, available_balance,
         ledger_balance, status, created_by, approved_by, approved_at, opened_at,
         closed_at, remarks)
    VALUES
        (p_client_id, p_account_number, p_account_type, p_currency_code, p_available_balance,
         p_ledger_balance, p_status, p_created_by, p_approved_by, p_approved_at, p_opened_at,
         p_closed_at, p_remarks);
    SET p_account_id = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_account_update(
    IN p_account_id BIGINT, IN p_client_id BIGINT, IN p_account_number VARCHAR(34),
    IN p_account_type VARCHAR(30), IN p_currency_code VARCHAR(3),
    IN p_available_balance DECIMAL(18,2), IN p_ledger_balance DECIMAL(18,2),
    IN p_status VARCHAR(20), IN p_created_by BIGINT, IN p_approved_by BIGINT,
    IN p_approved_at DATETIME, IN p_opened_at DATETIME, IN p_closed_at DATETIME,
    IN p_remarks VARCHAR(255))
BEGIN
    UPDATE accounts
    SET client_id = p_client_id, account_number = p_account_number, account_type = p_account_type,
        currency_code = p_currency_code, available_balance = p_available_balance,
        ledger_balance = p_ledger_balance, status = p_status, created_by = p_created_by,
        approved_by = p_approved_by, approved_at = p_approved_at, opened_at = p_opened_at,
        closed_at = p_closed_at, remarks = p_remarks
    WHERE account_id = p_account_id;
END$$

DELIMITER ;

-- transaction_requests

DROP PROCEDURE IF EXISTS sp_transaction_request_find_by_id;
DROP PROCEDURE IF EXISTS sp_transaction_request_find_by_client_ordered;
DROP PROCEDURE IF EXISTS sp_transaction_request_find_by_status;
DROP PROCEDURE IF EXISTS sp_transaction_request_find_related_to_client;
DROP PROCEDURE IF EXISTS sp_transaction_request_find_distinct_recipients_by_client;
DROP PROCEDURE IF EXISTS sp_transaction_request_count_by_status;
DROP PROCEDURE IF EXISTS sp_transaction_request_insert;
DROP PROCEDURE IF EXISTS sp_transaction_request_update;

DELIMITER $$

CREATE PROCEDURE sp_transaction_request_find_by_id(IN p_transaction_id BIGINT)
BEGIN
    SELECT * FROM transaction_requests WHERE transaction_id = p_transaction_id;
END$$

CREATE PROCEDURE sp_transaction_request_find_by_client_ordered(IN p_client_id BIGINT)
BEGIN
    SELECT * FROM transaction_requests WHERE client_id = p_client_id ORDER BY created_at DESC;
END$$

CREATE PROCEDURE sp_transaction_request_find_by_status(IN p_status VARCHAR(20))
BEGIN
    SELECT * FROM transaction_requests WHERE status = p_status;
END$$

-- A transaction "relates to" a client either directly (they requested it) or indirectly
-- (it deposits into one of their accounts) — same logic as the old JPQL/native version.
CREATE PROCEDURE sp_transaction_request_find_related_to_client(IN p_client_id BIGINT)
BEGIN
    SELECT * FROM transaction_requests
    WHERE client_id = p_client_id
       OR to_account_id IN (SELECT account_id FROM accounts WHERE client_id = p_client_id)
    ORDER BY created_at DESC;
END$$

-- Distinct account numbers this client has sent a TRANSFER to before — feeds the "pick
-- from history" dropdown on the New Transaction form (frontend still allows typing a new
-- account number too; this just supplies suggestions, it isn't a hard whitelist).
CREATE PROCEDURE sp_transaction_request_find_distinct_recipients_by_client(IN p_client_id BIGINT)
BEGIN
    SELECT DISTINCT a.account_number
    FROM transaction_requests t
    JOIN accounts from_acc ON from_acc.account_id = t.from_account_id
    JOIN accounts a ON a.account_id = t.to_account_id
    WHERE from_acc.client_id = p_client_id AND t.transaction_type = 'TRANSFER'
    ORDER BY a.account_number;
END$$

CREATE PROCEDURE sp_transaction_request_count_by_status(IN p_status VARCHAR(20), OUT p_count BIGINT)
BEGIN
    SELECT COUNT(*) INTO p_count FROM transaction_requests WHERE status = p_status;
END$$

CREATE PROCEDURE sp_transaction_request_insert(
    IN p_request_reference VARCHAR(64), IN p_transaction_type VARCHAR(20),
    IN p_from_account_id BIGINT, IN p_to_account_id BIGINT, IN p_amount DECIMAL(18,2),
    IN p_currency_code VARCHAR(3), IN p_client_id BIGINT, IN p_requested_by BIGINT,
    IN p_status VARCHAR(20), IN p_employee_verified_by BIGINT, IN p_employee_verified_at DATETIME,
    IN p_admin_approved_by BIGINT, IN p_admin_approved_at DATETIME, IN p_rejection_reason VARCHAR(255),
    IN p_created_at DATETIME, IN p_updated_at DATETIME, IN p_executed_at DATETIME,
    OUT p_transaction_id BIGINT)
BEGIN
    INSERT INTO transaction_requests
        (request_reference, transaction_type, from_account_id, to_account_id, amount,
         currency_code, client_id, requested_by, status, employee_verified_by,
         employee_verified_at, admin_approved_by, admin_approved_at, rejection_reason,
         created_at, updated_at, executed_at)
    VALUES
        (p_request_reference, p_transaction_type, p_from_account_id, p_to_account_id, p_amount,
         p_currency_code, p_client_id, p_requested_by, p_status, p_employee_verified_by,
         p_employee_verified_at, p_admin_approved_by, p_admin_approved_at, p_rejection_reason,
         p_created_at, p_updated_at, p_executed_at);
    SET p_transaction_id = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_transaction_request_update(
    IN p_transaction_id BIGINT, IN p_request_reference VARCHAR(64), IN p_transaction_type VARCHAR(20),
    IN p_from_account_id BIGINT, IN p_to_account_id BIGINT, IN p_amount DECIMAL(18,2),
    IN p_currency_code VARCHAR(3), IN p_client_id BIGINT, IN p_requested_by BIGINT,
    IN p_status VARCHAR(20), IN p_employee_verified_by BIGINT, IN p_employee_verified_at DATETIME,
    IN p_admin_approved_by BIGINT, IN p_admin_approved_at DATETIME, IN p_rejection_reason VARCHAR(255),
    IN p_created_at DATETIME, IN p_updated_at DATETIME, IN p_executed_at DATETIME)
BEGIN
    UPDATE transaction_requests
    SET request_reference = p_request_reference, transaction_type = p_transaction_type,
        from_account_id = p_from_account_id, to_account_id = p_to_account_id, amount = p_amount,
        currency_code = p_currency_code, client_id = p_client_id, requested_by = p_requested_by,
        status = p_status, employee_verified_by = p_employee_verified_by,
        employee_verified_at = p_employee_verified_at, admin_approved_by = p_admin_approved_by,
        admin_approved_at = p_admin_approved_at, rejection_reason = p_rejection_reason,
        created_at = p_created_at, updated_at = p_updated_at, executed_at = p_executed_at
    WHERE transaction_id = p_transaction_id;
END$$

DELIMITER ;

-- transaction_approvals

DROP PROCEDURE IF EXISTS sp_transaction_approval_insert;
DROP PROCEDURE IF EXISTS sp_transaction_approval_update;

DELIMITER $$

CREATE PROCEDURE sp_transaction_approval_insert(
    IN p_transaction_id BIGINT, IN p_approved_by BIGINT, IN p_approval_level VARCHAR(20),
    IN p_decision VARCHAR(20), IN p_remarks VARCHAR(255), IN p_approved_at DATETIME,
    OUT p_approval_id BIGINT)
BEGIN
    INSERT INTO transaction_approvals
        (transaction_id, approved_by, approval_level, decision, remarks, approved_at)
    VALUES
        (p_transaction_id, p_approved_by, p_approval_level, p_decision, p_remarks, p_approved_at);
    SET p_approval_id = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_transaction_approval_update(
    IN p_approval_id BIGINT, IN p_transaction_id BIGINT, IN p_approved_by BIGINT,
    IN p_approval_level VARCHAR(20), IN p_decision VARCHAR(20), IN p_remarks VARCHAR(255),
    IN p_approved_at DATETIME)
BEGIN
    UPDATE transaction_approvals
    SET transaction_id = p_transaction_id, approved_by = p_approved_by,
        approval_level = p_approval_level, decision = p_decision, remarks = p_remarks,
        approved_at = p_approved_at
    WHERE approval_id = p_approval_id;
END$$

DELIMITER ;

-- account_audit_log

DROP PROCEDURE IF EXISTS sp_account_audit_log_insert;
DROP PROCEDURE IF EXISTS sp_account_audit_log_update;

DELIMITER $$

CREATE PROCEDURE sp_account_audit_log_insert(
    IN p_entity_type VARCHAR(50), IN p_entity_id BIGINT, IN p_action_type VARCHAR(50),
    IN p_performed_by BIGINT, IN p_previous_value JSON, IN p_new_value JSON,
    IN p_remarks VARCHAR(255), IN p_created_at DATETIME, OUT p_audit_id BIGINT)
BEGIN
    INSERT INTO account_audit_log
        (entity_type, entity_id, action_type, performed_by, previous_value, new_value,
         remarks, created_at)
    VALUES
        (p_entity_type, p_entity_id, p_action_type, p_performed_by, p_previous_value, p_new_value,
         p_remarks, p_created_at);
    SET p_audit_id = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_account_audit_log_update(
    IN p_audit_id BIGINT, IN p_entity_type VARCHAR(50), IN p_entity_id BIGINT,
    IN p_action_type VARCHAR(50), IN p_performed_by BIGINT, IN p_previous_value JSON,
    IN p_new_value JSON, IN p_remarks VARCHAR(255), IN p_created_at DATETIME)
BEGIN
    UPDATE account_audit_log
    SET entity_type = p_entity_type, entity_id = p_entity_id, action_type = p_action_type,
        performed_by = p_performed_by, previous_value = p_previous_value, new_value = p_new_value,
        remarks = p_remarks, created_at = p_created_at
    WHERE audit_id = p_audit_id;
END$$

DELIMITER ;


DROP PROCEDURE IF EXISTS sp_branch_find_all;
DROP PROCEDURE IF EXISTS sp_branch_find_by_code;
DROP PROCEDURE IF EXISTS sp_branch_exists;

DELIMITER $$

CREATE PROCEDURE sp_branch_find_all()
BEGIN
    SELECT * FROM branches ORDER BY branch_name;
END$$

CREATE PROCEDURE sp_branch_find_by_code(IN p_branch_code VARCHAR(20))
BEGIN
    SELECT * FROM branches WHERE branch_code = p_branch_code;
END$$

CREATE PROCEDURE sp_branch_exists(IN p_branch_code VARCHAR(20), OUT p_result TINYINT(1))
BEGIN
    SELECT COUNT(*) > 0 INTO p_result FROM branches WHERE branch_code = p_branch_code;
END$$

DELIMITER ;
