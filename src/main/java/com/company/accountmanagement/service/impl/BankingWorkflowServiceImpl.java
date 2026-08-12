package com.company.accountmanagement.service.impl;

import com.company.accountmanagement.dto.banking.ClientAccountRequest;
import com.company.accountmanagement.dto.banking.ClientRegisterRequest;
import com.company.accountmanagement.dto.banking.DirectDeactivationRequest;
import com.company.accountmanagement.dto.banking.EmployeeCreateRequest;
import com.company.accountmanagement.dto.banking.LoginRequest;
import com.company.accountmanagement.dto.banking.ReviewDecisionRequest;
import com.company.accountmanagement.dto.banking.TransactionCreateRequest;
import com.company.accountmanagement.entity.*;
import com.company.accountmanagement.exception.DuplicateRecordException;
import com.company.accountmanagement.exception.InvalidParameterException;
import com.company.accountmanagement.exception.RecordNotFoundException;
import com.company.accountmanagement.repository.*;
import com.company.accountmanagement.service.BankingWorkflowService;
import com.company.accountmanagement.util.JwtUtil;
import com.company.accountmanagement.util.PasswordEncoder;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@ApplicationScoped
public class BankingWorkflowServiceImpl implements BankingWorkflowService {

    private final AppUserRepository appUserRepository;
    private final ClientProfileRepository clientProfileRepository;
    private final EmployeeProfileRepository employeeProfileRepository;
    private final AccountRepository accountRepository;
    private final TransactionRequestRepository transactionRequestRepository;
    private final TransactionApprovalRepository transactionApprovalRepository;
    private final AccountAuditLogRepository accountAuditLogRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Inject
    public BankingWorkflowServiceImpl(AppUserRepository appUserRepository,
            ClientProfileRepository clientProfileRepository,
            EmployeeProfileRepository employeeProfileRepository,
            AccountRepository accountRepository,
            TransactionRequestRepository transactionRequestRepository,
            TransactionApprovalRepository transactionApprovalRepository,
            AccountAuditLogRepository accountAuditLogRepository,
            BranchRepository branchRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {
        this.appUserRepository = appUserRepository;
        this.clientProfileRepository = clientProfileRepository;
        this.employeeProfileRepository = employeeProfileRepository;
        this.accountRepository = accountRepository;
        this.transactionRequestRepository = transactionRequestRepository;
        this.transactionApprovalRepository = transactionApprovalRepository;
        this.accountAuditLogRepository = accountAuditLogRepository;
        this.branchRepository = branchRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public List<Branch> getBranches() {
        return branchRepository.findAll();
    }

    @Override
    @Transactional
    public ClientProfile registerClient(ClientRegisterRequest request) {
        if (appUserRepository.existsByUsernameIgnoreCaseOrEmailIgnoreCase(request.username(), request.email())) {
            throw new DuplicateRecordException("Username or email already exists");
        }

        Branch branch = branchRepository.findByCode(request.branchCode())
                .orElseThrow(() -> new InvalidParameterException("Unknown branchCode: " + request.branchCode()));

        LocalDateTime now = LocalDateTime.now();
        AppUser user = appUserRepository.save(AppUser.builder()
                .username(request.username())
                .passwordHash(passwordEncoder.encode(request.password()))
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .fullName(request.fullName())
                .role(UserRole.CLIENT)
                .status(UserStatus.PENDING)
                .createdAt(now)
                .updatedAt(now)
                .build());

        ClientProfile profile = clientProfileRepository.save(ClientProfile.builder()
                .clientId(user.getUserId())
                .userId(user.getUserId())
                .dateOfBirth(request.dateOfBirth())
                .nationalId(request.nationalId())
                .addressLine1(request.addressLine1())
                .addressLine2(request.addressLine2())
                .city(request.city())
                .branchCode(branch.getBranchCode())
                .branchName(branch.getBranchName())
                .kycStatus(KycStatus.PENDING)
                .createdAt(now)
                .updatedAt(now)
                .build());

        audit(AuditEntityType.USER, user.getUserId(), AuditActionType.CREATED, user.getUserId(), "client registered",
                null, null);
        return profile;
    }

    @Override
    @Transactional
    public Map<String, Object> login(LoginRequest request) {
        AppUser user = appUserRepository.findByUsername(request.username())
                .orElseThrow(() -> new RecordNotFoundException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new RecordNotFoundException("Invalid username or password");
        }

        switch (user.getStatus()) {
            case PENDING -> throw new InvalidParameterException(
                    "Your registration is still pending approval");
            case REJECTED -> throw new InvalidParameterException(
                    "Your registration was rejected — contact support for details");
            case LOCKED -> throw new InvalidParameterException(
                    "Your account is locked — contact support");
            case INACTIVE -> throw new InvalidParameterException(
                    "Your account is inactive — contact support");
            case DEACTIVATION_PENDING -> throw new InvalidParameterException(
                    "Your account deactivation is pending approval");
            case ACTIVE -> {
                // proceed
            }
        }

        user.setLastLoginAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        appUserRepository.save(user);

        audit(AuditEntityType.USER, user.getUserId(), AuditActionType.LOGIN, user.getUserId(), "login", null, null);

        String token = jwtUtil.generate(user.getUserId(), user.getRole().name());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("userId", user.getUserId());
        response.put("username", user.getUsername());
        response.put("fullName", user.getFullName());
        response.put("role", user.getRole());
        response.put("status", user.getStatus());
        return response;
    }

    @Override
    public ClientProfile getClientProfile(Long clientId) {
        ClientProfile profile = clientProfileRepository.findByIdOptional(clientId)
                .orElseThrow(() -> new RecordNotFoundException("Client profile not found for clientId=" + clientId));
        appUserRepository.findByIdOptional(profile.getUserId()).ifPresent(u -> profile.setUsername(u.getUsername()));
        return profile;
    }

    @Override
    public Map<String, Object> getMyProfile(Long userId) {
        AppUser user = appUserRepository.findByIdOptional(userId)
                .orElseThrow(() -> new RecordNotFoundException("User not found for userId=" + userId));

        Map<String, Object> response = new HashMap<>();
        response.put("userId", user.getUserId());
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("phoneNumber", user.getPhoneNumber());
        response.put("fullName", user.getFullName());
        response.put("role", user.getRole());
        response.put("status", user.getStatus());
        response.put("createdAt", user.getCreatedAt());
        response.put("lastLoginAt", user.getLastLoginAt());

        switch (user.getRole()) {
            case CLIENT -> clientProfileRepository.findByIdOptional(userId).ifPresent(p -> {
                response.put("clientId", p.getClientId());
                response.put("kycStatus", p.getKycStatus());
                response.put("dateOfBirth", p.getDateOfBirth());
                response.put("nationalId", p.getNationalId());
                response.put("addressLine1", p.getAddressLine1());
                response.put("addressLine2", p.getAddressLine2());
                response.put("city", p.getCity());
                response.put("branchCode", p.getBranchCode());
                response.put("branchName", p.getBranchName());
            });
            case EMPLOYEE -> employeeProfileRepository.findByIdOptional(userId).ifPresent(p -> {
                response.put("employeeId", p.getEmployeeId());
                response.put("employeeCode", p.getEmployeeCode());
                response.put("department", p.getDepartment());
                response.put("jobTitle", p.getJobTitle());
                response.put("isActive", p.getIsActive());
                response.put("hiredAt", p.getHiredAt());
            });
            case ADMIN -> {
                // No dedicated profile table for admins — the AppUser fields above cover it.
            }
        }
        return response;
    }

    @Override
    @Transactional
    public TransactionRequest createTransactionRequest(TransactionCreateRequest request) {
        validateTransactionRequest(request);

        Long resolvedToAccountId = request.toAccountId();
        if (resolvedToAccountId == null && request.toAccountNumber() != null) {
            resolvedToAccountId = accountRepository.findByAccountNumber(request.toAccountNumber())
                    .orElseThrow(() -> new RecordNotFoundException(
                            "No account found with number: " + request.toAccountNumber()))
                    .getAccountId();
        }

        LocalDateTime now = LocalDateTime.now();
        String reference = "TXN-" + now.toString().replace("-", "").replace(":", "").replace(".", "");

        TransactionRequest entity = transactionRequestRepository.save(TransactionRequest.builder()
                .requestReference(reference)
                .transactionType(request.transactionType())
                .fromAccountId(request.fromAccountId())
                .toAccountId(resolvedToAccountId)
                .amount(request.amount())
                .currencyCode(request.currencyCode())
                .clientId(request.clientId())
                .requestedBy(request.requestedBy())
                .status(TransactionStatus.PENDING_EMPLOYEE)
                .createdAt(now)
                .updatedAt(now)
                .build());

        audit(AuditEntityType.TRANSACTION, entity.getTransactionId(), AuditActionType.CREATED, request.requestedBy(),
                "transaction requested", null, null);
        return entity;
    }

    @Override
    public List<TransactionRequest> getClientTransactionHistory(Long clientId) {
        return transactionRequestRepository.findAllRelatedToClient(clientId);
    }

    @Override
    public List<String> getTransferRecipientHistory(Long clientId) {
        return transactionRequestRepository.findDistinctTransferRecipientsByClient(clientId);
    }

    @Override
    @Transactional
    public Account requestAccountOpening(ClientAccountRequest request) {
        clientProfileRepository.findByIdOptional(request.clientId())
                .orElseThrow(() -> new RecordNotFoundException("Client not found for clientId=" + request.clientId()));

        String accountNumber = generateAccountNumber(request.accountType(), request.currencyCode());

        LocalDateTime now = LocalDateTime.now();
        Account account = accountRepository.save(Account.builder()
                .clientId(request.clientId())
                .accountNumber(accountNumber)
                .accountType(request.accountType())
                .currencyCode(request.currencyCode())
                .availableBalance(BigDecimal.ZERO)
                .ledgerBalance(BigDecimal.ZERO)
                .status(AccountStatus.PENDING)
                .createdBy(request.clientId())
                .openedAt(now)
                .build());

        audit(AuditEntityType.ACCOUNT, account.getAccountId(), AuditActionType.CREATED, request.clientId(),
                "account requested by client", null, null);
        return account;
    }

    private String generateAccountNumber(AccountType accountType, String currencyCode) {
        String prefix = accountType.name().length() >= 3 ? accountType.name().substring(0, 3) : accountType.name();
        String candidate;
        do {
            candidate = prefix + "-" + currencyCode + "-" + System.currentTimeMillis()
                    + ThreadLocalRandom.current().nextInt(100, 1000);
        } while (accountRepository.findByAccountNumber(candidate).isPresent());
        return candidate;
    }

    @Override
    public List<Account> getClientAccounts(Long clientId) {
        return accountRepository.findByClientId(clientId);
    }

    @Override
    public List<Account> getPendingAccounts() {
        return accountRepository.findByStatus(AccountStatus.PENDING);
    }

    @Override
    @Transactional
    public TransactionRequest verifyTransaction(Long transactionId, ReviewDecisionRequest request) {
        TransactionRequest transaction = transactionRequestRepository.findByIdOptional(transactionId)
                .orElseThrow(
                        () -> new RecordNotFoundException("Transaction not found for transactionId=" + transactionId));

        if (transaction.getStatus() != TransactionStatus.PENDING_EMPLOYEE) {
            throw new InvalidParameterException("Transaction is not waiting for employee verification");
        }

        LocalDateTime now = LocalDateTime.now();
        transaction.setEmployeeVerifiedBy(request.reviewedBy());
        transaction.setEmployeeVerifiedAt(now);
        transaction.setUpdatedAt(now);

        if (request.decision() == ApprovalDecision.REJECTED) {
            transaction.setStatus(TransactionStatus.REJECTED);
            transaction.setRejectionReason(request.remarks());
            transactionRequestRepository.save(transaction);
            transactionApprovalRepository.save(TransactionApproval.builder()
                    .transactionId(transactionId)
                    .approvedBy(request.reviewedBy())
                    .approvalLevel(ApprovalLevel.EMPLOYEE)
                    .decision(ApprovalDecision.REJECTED)
                    .remarks(request.remarks())
                    .approvedAt(now)
                    .build());
            audit(AuditEntityType.TRANSACTION, transactionId, AuditActionType.REJECTED, request.reviewedBy(),
                    request.remarks(), null, null);
            return transaction;
        }

        applyTransaction(transaction);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setExecutedAt(now);
        transactionRequestRepository.save(transaction);
        transactionApprovalRepository.save(TransactionApproval.builder()
                .transactionId(transactionId)
                .approvedBy(request.reviewedBy())
                .approvalLevel(ApprovalLevel.EMPLOYEE)
                .decision(ApprovalDecision.APPROVED)
                .remarks(request.remarks())
                .approvedAt(now)
                .build());

        audit(AuditEntityType.TRANSACTION, transactionId, AuditActionType.APPROVED, request.reviewedBy(),
                request.remarks(), null, null);
        return transaction;
    }

    @Override
    @Transactional
    public EmployeeProfile createEmployee(EmployeeCreateRequest request) {
        if (appUserRepository.existsByUsernameIgnoreCaseOrEmailIgnoreCase(request.username(), request.email())) {
            throw new DuplicateRecordException("Username or email already exists");
        }

        LocalDateTime now = LocalDateTime.now();
        AppUser user = appUserRepository.save(AppUser.builder()
                .username(request.username())
                .passwordHash(passwordEncoder.encode(request.password()))
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .fullName(request.fullName())
                .role(UserRole.EMPLOYEE)
                .status(UserStatus.PENDING)
                .createdAt(now)
                .updatedAt(now)
                .build());

        String employeeCode = "EMP" + String.format("%05d", user.getUserId());

        EmployeeProfile profile = employeeProfileRepository.save(EmployeeProfile.builder()
                .employeeId(user.getUserId())
                .userId(user.getUserId())
                .employeeCode(employeeCode)
                .department(request.department())
                .jobTitle(request.jobTitle())
                .managerId(request.managerId())
                .isActive(false)
                .hiredAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build());

        audit(AuditEntityType.USER, user.getUserId(), AuditActionType.CREATED, user.getUserId(),
                "employee signed up, pending admin approval",
                null, null);
        return profile;
    }

    @Override
    public List<EmployeeProfile> listEmployees() {
        List<EmployeeProfile> employees = employeeProfileRepository.findAllOrderByCreatedAtDesc();
        employees.forEach(e -> appUserRepository.findByIdOptional(e.getUserId())
                .ifPresent(u -> e.setUserStatus(u.getStatus().name())));
        return employees;
    }

    @Override
    public List<EmployeeProfile> getPendingEmployeeRegistrations() {
        List<AppUser> pendingUsers = appUserRepository.findByRoleAndStatus(UserRole.EMPLOYEE, UserStatus.PENDING);
        return pendingUsers.stream()
                .map(u -> {
                    EmployeeProfile profile = employeeProfileRepository.findByIdOptional(u.getUserId())
                            .orElseThrow(() -> new RecordNotFoundException(
                                    "EmployeeProfile missing for userId=" + u.getUserId()));
                    profile.setUserStatus(u.getStatus().name());
                    return profile;
                })
                .toList();
    }

    @Override
    public EmployeeProfile reviewEmployeeRegistration(Long employeeId, ReviewDecisionRequest request) {
        EmployeeProfile profile = employeeProfileRepository.findByIdOptional(employeeId)
                .orElseThrow(() -> new RecordNotFoundException("Employee not found for employeeId=" + employeeId));

        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));

        if (user.getStatus() != UserStatus.PENDING) {
            throw new InvalidParameterException("Employee registration is not pending review");
        }

        LocalDateTime now = LocalDateTime.now();
        profile.setApprovedBy(request.reviewedBy());
        profile.setApprovedAt(now);
        profile.setUpdatedAt(now);
        user.setUpdatedAt(now);

        if (request.decision() == ApprovalDecision.REJECTED) {
            user.setStatus(UserStatus.REJECTED);
            profile.setIsActive(false);
            appUserRepository.save(user);
            employeeProfileRepository.save(profile);
            audit(AuditEntityType.USER, employeeId, AuditActionType.REJECTED, request.reviewedBy(), request.remarks(),
                    null, null);
            return profile;
        }

        user.setStatus(UserStatus.ACTIVE);
        profile.setIsActive(true);
        appUserRepository.save(user);
        employeeProfileRepository.save(profile);
        audit(AuditEntityType.USER, employeeId, AuditActionType.APPROVED, request.reviewedBy(), request.remarks(), null,
                null);
        return profile;
    }

    @Override
    public EmployeeProfile getEmployeeById(Long employeeId) {
        return employeeProfileRepository.findByIdOptional(employeeId)
                .orElseThrow(() -> new RecordNotFoundException("Employee not found for employeeId=" + employeeId));
    }

    @Override
    public Map<String, Object> getEmployeeProfile(Long employeeId) {
        EmployeeProfile profile = employeeProfileRepository.findByIdOptional(employeeId)
                .orElseThrow(
                        () -> new RecordNotFoundException("Employee profile not found for employeeId=" + employeeId));
        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));

        Map<String, Object> response = new HashMap<>();
        response.put("employeeId", profile.getEmployeeId());
        response.put("userId", profile.getUserId());
        response.put("employeeCode", profile.getEmployeeCode());
        response.put("department", profile.getDepartment());
        response.put("jobTitle", profile.getJobTitle());
        response.put("managerId", profile.getManagerId());
        response.put("isActive", profile.getIsActive());
        response.put("approvedBy", profile.getApprovedBy());
        response.put("approvedAt", profile.getApprovedAt());
        response.put("hiredAt", profile.getHiredAt());
        response.put("createdAt", profile.getCreatedAt());
        response.put("updatedAt", profile.getUpdatedAt());
        response.put("userStatus", user.getStatus().name());
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("phoneNumber", user.getPhoneNumber());
        response.put("fullName", user.getFullName());
        response.put("role", user.getRole());
        response.put("lastLoginAt", user.getLastLoginAt());
        return response;
    }

    @Override
    public List<ClientProfile> getAllClients() {
        List<ClientProfile> clients = clientProfileRepository.findAllOrderByCreatedAtDesc();
        clients.forEach(c -> appUserRepository.findByIdOptional(c.getUserId()).ifPresent(u -> {
            c.setUsername(u.getUsername());
            c.setUserStatus(u.getStatus().name());
        }));
        return clients;
    }

    @Override
    public List<ClientProfile> getPendingClientRegistrations() {
        return clientProfileRepository.findByKycStatus(KycStatus.PENDING);
    }

    @Override
    @Transactional
    public ClientProfile reviewClientRegistration(Long clientId, ReviewDecisionRequest request) {
        ClientProfile profile = clientProfileRepository.findByIdOptional(clientId)
                .orElseThrow(() -> new RecordNotFoundException("Client not found for clientId=" + clientId));

        if (profile.getKycStatus() != KycStatus.PENDING) {
            throw new InvalidParameterException("Client registration is not pending review");
        }

        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));

        LocalDateTime now = LocalDateTime.now();
        profile.setApprovedBy(request.reviewedBy());
        profile.setApprovedAt(now);
        profile.setUpdatedAt(now);
        user.setUpdatedAt(now);

        if (request.decision() == ApprovalDecision.REJECTED) {
            profile.setKycStatus(KycStatus.REJECTED);
            user.setStatus(UserStatus.REJECTED);
            clientProfileRepository.save(profile);
            appUserRepository.save(user);
            audit(AuditEntityType.USER, clientId, AuditActionType.REJECTED, request.reviewedBy(), request.remarks(),
                    null, null);
            return profile;
        }

        profile.setKycStatus(KycStatus.VERIFIED);
        user.setStatus(UserStatus.ACTIVE);
        clientProfileRepository.save(profile);
        appUserRepository.save(user);
        audit(AuditEntityType.USER, clientId, AuditActionType.APPROVED, request.reviewedBy(), request.remarks(),
                null, null);
        return profile;
    }

    @Override
    @Transactional
    public Account reviewAccountCreation(Long accountId, ReviewDecisionRequest request) {
        Account account = accountRepository.findByIdOptional(accountId)
                .orElseThrow(() -> new RecordNotFoundException("Account not found for accountId=" + accountId));

        if (account.getStatus() != AccountStatus.PENDING) {
            throw new InvalidParameterException("Account is not pending review");
        }

        LocalDateTime now = LocalDateTime.now();
        account.setApprovedBy(request.reviewedBy());
        account.setApprovedAt(now);
        account.setRemarks(request.remarks());

        if (request.decision() == ApprovalDecision.REJECTED) {
            account.setStatus(AccountStatus.REJECTED);
            accountRepository.save(account);
            audit(AuditEntityType.ACCOUNT, accountId, AuditActionType.REJECTED, request.reviewedBy(), request.remarks(),
                    null, null);
            return account;
        }

        account.setStatus(AccountStatus.ACTIVE);
        accountRepository.save(account);
        audit(AuditEntityType.ACCOUNT, accountId, AuditActionType.APPROVED, request.reviewedBy(), request.remarks(),
                null, null);
        return account;
    }

    @Override
    public List<TransactionRequest> getPendingTransactions() {
        return transactionRequestRepository.findByStatus(TransactionStatus.PENDING_EMPLOYEE);
    }

    @Override
    public long countActiveEmployees() {
        return appUserRepository.countByRoleAndStatus(UserRole.EMPLOYEE, UserStatus.ACTIVE);
    }

    @Override
    public long countVerifiedClients() {
        return clientProfileRepository.countByKycStatus(KycStatus.VERIFIED);
    }

    @Override
    public long countActiveAccounts() {
        return accountRepository.countByStatus(AccountStatus.ACTIVE);
    }

    @Override
    public long countNonPendingAccounts() {
        return accountRepository.countExcludingStatuses(AccountStatus.PENDING, AccountStatus.REJECTED);
    }

    @Override
    public long countCompletedTransactions() {
        return transactionRequestRepository.countByStatus(TransactionStatus.COMPLETED);
    }

    @Override
    @Transactional
    public AppUser deactivateEmployee(Long employeeId) {
        EmployeeProfile profile = employeeProfileRepository.findByIdOptional(employeeId)
                .orElseThrow(() -> new RecordNotFoundException("Employee not found for employeeId=" + employeeId));
        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));
        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new InvalidParameterException("Employee is already inactive");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setStatus(UserStatus.INACTIVE);
        user.setUpdatedAt(now);
        profile.setIsActive(false);
        profile.setUpdatedAt(now);
        appUserRepository.save(user);
        employeeProfileRepository.save(profile);
        audit(AuditEntityType.USER, employeeId, AuditActionType.UPDATED, employeeId, "employee deactivated", null,
                null);
        return user;
    }

    @Override
    @Transactional
    public AppUser deactivateClient(Long clientId) {
        ClientProfile profile = clientProfileRepository.findByIdOptional(clientId)
                .orElseThrow(() -> new RecordNotFoundException("Client not found for clientId=" + clientId));
        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));
        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new InvalidParameterException("Client is already inactive");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setStatus(UserStatus.INACTIVE);
        user.setUpdatedAt(now);
        profile.setUpdatedAt(now);
        appUserRepository.save(user);
        clientProfileRepository.save(profile);
        accountRepository.deactivateActiveAccountsByClientId(clientId);
        audit(AuditEntityType.USER, clientId, AuditActionType.UPDATED, clientId,
                "client deactivated, accounts set to inactive", null, null);
        return user;
    }

    @Override
    @Transactional
    public Account deactivateAccount(Long accountId, Long requestingClientId) {
        Account account = accountRepository.findByIdOptional(accountId)
                .orElseThrow(() -> new RecordNotFoundException("Account not found for accountId=" + accountId));
        if (!account.getClientId().equals(requestingClientId)) {
            throw new InvalidParameterException("Account does not belong to the requesting client");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidParameterException("Only active accounts can be deactivated");
        }
        account.setStatus(AccountStatus.INACTIVE);
        accountRepository.save(account);
        audit(AuditEntityType.ACCOUNT, accountId, AuditActionType.UPDATED, requestingClientId,
                "account deactivated by client", null, null);
        return account;
    }

    @Override
    @Transactional
    public AppUser deactivateEmployeeDirectly(Long employeeId, DirectDeactivationRequest request) {
        EmployeeProfile profile = employeeProfileRepository.findByIdOptional(employeeId)
                .orElseThrow(() -> new RecordNotFoundException("Employee not found for employeeId=" + employeeId));
        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));
        if (user.getStatus() == UserStatus.DEACTIVATION_PENDING) {
            throw new InvalidParameterException("Employee has a pending deactivation request");
        }
        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new InvalidParameterException("Employee is already inactive");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setStatus(UserStatus.INACTIVE);
        user.setUpdatedAt(now);
        profile.setIsActive(false);
        profile.setUpdatedAt(now);
        appUserRepository.save(user);
        employeeProfileRepository.save(profile);
        String auditRemarks = "Employee directly deactivated by admin, bypassed maker-checker approval flow. Admin ID: "
                + request.deactivatedBy();
        if (request.remarks() != null && !request.remarks().isBlank()) {
            auditRemarks += ". Remarks: " + request.remarks();
        }
        audit(AuditEntityType.USER, employeeId, AuditActionType.UPDATED, request.deactivatedBy(), auditRemarks, null,
                null);
        return user;
    }

    @Override
    @Transactional
    public ClientProfile deactivateClientDirectly(Long clientId, DirectDeactivationRequest request) {
        ClientProfile profile = clientProfileRepository.findByIdOptional(clientId)
                .orElseThrow(() -> new RecordNotFoundException("Client not found for clientId=" + clientId));
        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));
        if (user.getStatus() == UserStatus.DEACTIVATION_PENDING) {
            throw new InvalidParameterException("Client has a pending deactivation request");
        }
        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new InvalidParameterException("Client is already inactive");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setStatus(UserStatus.INACTIVE);
        user.setUpdatedAt(now);
        profile.setUpdatedAt(now);
        appUserRepository.save(user);
        clientProfileRepository.save(profile);
        accountRepository.deactivateActiveAccountsByClientId(clientId);
        audit(AuditEntityType.USER, clientId, AuditActionType.UPDATED, request.deactivatedBy(),
                "Client directly deactivated by admin, accounts set to inactive", null, null);
        return profile;
    }

    @Override
    @Transactional
    public Account deactivateAccountDirectly(Long accountId, DirectDeactivationRequest request) {
        Account account = accountRepository.findByIdOptional(accountId)
                .orElseThrow(() -> new RecordNotFoundException("Account not found for accountId=" + accountId));
        if (account.getStatus() == AccountStatus.DEACTIVATION_PENDING) {
            throw new InvalidParameterException("Account has a pending deactivation request");
        }
        if (account.getStatus() == AccountStatus.INACTIVE) {
            throw new InvalidParameterException("Account is already inactive");
        }
        account.setStatus(AccountStatus.INACTIVE);
        accountRepository.save(account);
        audit(AuditEntityType.ACCOUNT, accountId, AuditActionType.UPDATED, request.deactivatedBy(),
                "Account directly deactivated by admin", null, null);
        return account;
    }

    @Override
    @Transactional
    public AppUser requestEmployeeDeactivation(Long employeeId) {
        EmployeeProfile profile = employeeProfileRepository.findByIdOptional(employeeId)
                .orElseThrow(() -> new RecordNotFoundException("Employee not found for employeeId=" + employeeId));
        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new InvalidParameterException("Only active employees can request deactivation");
        }
        user.setStatus(UserStatus.DEACTIVATION_PENDING);
        user.setUpdatedAt(LocalDateTime.now());
        appUserRepository.save(user);
        audit(AuditEntityType.USER, employeeId, AuditActionType.UPDATED, employeeId, "employee requested deactivation",
                null, null);
        return user;
    }

    @Override
    @Transactional
    public AppUser requestClientDeactivation(Long clientId) {
        ClientProfile profile = clientProfileRepository.findByIdOptional(clientId)
                .orElseThrow(() -> new RecordNotFoundException("Client not found for clientId=" + clientId));
        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new InvalidParameterException("Only active clients can request deactivation");
        }
        user.setStatus(UserStatus.DEACTIVATION_PENDING);
        user.setUpdatedAt(LocalDateTime.now());
        appUserRepository.save(user);
        audit(AuditEntityType.USER, clientId, AuditActionType.UPDATED, clientId, "client requested deactivation", null,
                null);
        return user;
    }

    @Override
    @Transactional
    public Account requestAccountDeactivation(Long accountId, Long requestingClientId) {
        Account account = accountRepository.findByIdOptional(accountId)
                .orElseThrow(() -> new RecordNotFoundException("Account not found for accountId=" + accountId));
        if (!account.getClientId().equals(requestingClientId)) {
            throw new InvalidParameterException("Account does not belong to the requesting client");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidParameterException("Only active accounts can request deactivation");
        }
        account.setStatus(AccountStatus.DEACTIVATION_PENDING);
        accountRepository.save(account);
        audit(AuditEntityType.ACCOUNT, accountId, AuditActionType.UPDATED, requestingClientId,
                "client requested account deactivation", null, null);
        return account;
    }

    @Override
    public List<Map<String, Object>> getPendingDeactivationEmployees() {
        return appUserRepository.findByRoleAndStatus(UserRole.EMPLOYEE, UserStatus.DEACTIVATION_PENDING)
                .stream()
                .map(u -> {
                    EmployeeProfile profile = employeeProfileRepository.findByIdOptional(u.getUserId())
                            .orElseThrow(() -> new RecordNotFoundException(
                                    "EmployeeProfile missing for userId=" + u.getUserId()));
                    Map<String, Object> map = new HashMap<>();
                    map.put("employeeId", profile.getEmployeeId());
                    map.put("userId", profile.getUserId());
                    map.put("employeeCode", profile.getEmployeeCode());
                    map.put("department", profile.getDepartment());
                    map.put("jobTitle", profile.getJobTitle());
                    map.put("isActive", profile.getIsActive());
                    map.put("fullName", u.getFullName());
                    map.put("username", u.getUsername());
                    map.put("email", u.getEmail());
                    map.put("status", u.getStatus().name());
                    map.put("hiredAt", profile.getHiredAt());
                    return map;
                })
                .toList();
    }

    @Override
    public List<Map<String, Object>> getPendingDeactivationClients() {
        return appUserRepository.findByRoleAndStatus(UserRole.CLIENT, UserStatus.DEACTIVATION_PENDING)
                .stream()
                .map(u -> {
                    ClientProfile profile = clientProfileRepository.findByIdOptional(u.getUserId())
                            .orElseThrow(() -> new RecordNotFoundException(
                                    "ClientProfile missing for userId=" + u.getUserId()));
                    Map<String, Object> map = new HashMap<>();
                    map.put("clientId", profile.getClientId());
                    map.put("userId", profile.getUserId());
                    map.put("kycStatus", profile.getKycStatus().name());
                    map.put("dateOfBirth", profile.getDateOfBirth());
                    map.put("nationalId", profile.getNationalId());
                    map.put("addressLine1", profile.getAddressLine1());
                    map.put("addressLine2", profile.getAddressLine2());
                    map.put("city", profile.getCity());
                    map.put("branchCode", profile.getBranchCode());
                    map.put("branchName", profile.getBranchName());
                    map.put("fullName", u.getFullName());
                    map.put("username", u.getUsername());
                    map.put("email", u.getEmail());
                    map.put("status", u.getStatus().name());
                    map.put("createdAt", profile.getCreatedAt());
                    return map;
                })
                .toList();
    }

    @Override
    public List<Map<String, Object>> getPendingDeactivationAccounts() {
        return accountRepository.findByStatus(AccountStatus.DEACTIVATION_PENDING)
                .stream()
                .map(a -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("accountId", a.getAccountId());
                    map.put("clientId", a.getClientId());
                    map.put("accountNumber", a.getAccountNumber());
                    map.put("accountType", a.getAccountType().name());
                    map.put("currencyCode", a.getCurrencyCode());
                    map.put("availableBalance", a.getAvailableBalance());
                    map.put("ledgerBalance", a.getLedgerBalance());
                    map.put("status", a.getStatus().name());
                    map.put("createdBy", a.getCreatedBy());
                    map.put("openedAt", a.getOpenedAt());
                    map.put("closedAt", a.getClosedAt());
                    map.put("remarks", a.getRemarks());
                    return map;
                })
                .toList();
    }

    @Override
    @Transactional
    public AppUser approveEmployeeDeactivation(Long employeeId, ReviewDecisionRequest request) {
        EmployeeProfile profile = employeeProfileRepository.findByIdOptional(employeeId)
                .orElseThrow(() -> new RecordNotFoundException("Employee not found for employeeId=" + employeeId));
        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));
        if (user.getStatus() != UserStatus.DEACTIVATION_PENDING) {
            throw new InvalidParameterException("Employee has no pending deactivation request");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setUpdatedAt(now);
        profile.setUpdatedAt(now);
        if (request.decision() == ApprovalDecision.REJECTED) {
            user.setStatus(UserStatus.ACTIVE);
            appUserRepository.save(user);
            employeeProfileRepository.save(profile);
            audit(AuditEntityType.USER, employeeId, AuditActionType.REJECTED, request.reviewedBy(), request.remarks(),
                    null, null);
            return user;
        }
        user.setStatus(UserStatus.INACTIVE);
        profile.setIsActive(false);
        appUserRepository.save(user);
        employeeProfileRepository.save(profile);
        audit(AuditEntityType.USER, employeeId, AuditActionType.APPROVED, request.reviewedBy(), request.remarks(), null,
                null);
        return user;
    }

    @Override
    @Transactional
    public AppUser approveClientDeactivation(Long clientId, ReviewDecisionRequest request) {
        ClientProfile profile = clientProfileRepository.findByIdOptional(clientId)
                .orElseThrow(() -> new RecordNotFoundException("Client not found for clientId=" + clientId));
        AppUser user = appUserRepository.findByIdOptional(profile.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("AppUser not found for userId=" + profile.getUserId()));
        if (user.getStatus() != UserStatus.DEACTIVATION_PENDING) {
            throw new InvalidParameterException("Client has no pending deactivation request");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setUpdatedAt(now);
        profile.setUpdatedAt(now);
        if (request.decision() == ApprovalDecision.REJECTED) {
            user.setStatus(UserStatus.ACTIVE);
            clientProfileRepository.save(profile);
            appUserRepository.save(user);
            audit(AuditEntityType.USER, clientId, AuditActionType.REJECTED, request.reviewedBy(), request.remarks(),
                    null, null);
            return user;
        }
        user.setStatus(UserStatus.INACTIVE);
        clientProfileRepository.save(profile);
        appUserRepository.save(user);
        accountRepository.deactivateActiveAccountsByClientId(clientId);
        audit(AuditEntityType.USER, clientId, AuditActionType.APPROVED, request.reviewedBy(),
                "client deactivated, accounts set to inactive", null, null);
        return user;
    }

    @Override
    @Transactional
    public Account approveAccountDeactivation(Long accountId, ReviewDecisionRequest request) {
        Account account = accountRepository.findByIdOptional(accountId)
                .orElseThrow(() -> new RecordNotFoundException("Account not found for accountId=" + accountId));
        if (account.getStatus() != AccountStatus.DEACTIVATION_PENDING) {
            throw new InvalidParameterException("Account has no pending deactivation request");
        }
        if (request.decision() == ApprovalDecision.REJECTED) {
            account.setStatus(AccountStatus.ACTIVE);
            accountRepository.save(account);
            audit(AuditEntityType.ACCOUNT, accountId, AuditActionType.REJECTED, request.reviewedBy(), request.remarks(),
                    null, null);
            return account;
        }
        account.setStatus(AccountStatus.INACTIVE);
        accountRepository.save(account);
        audit(AuditEntityType.ACCOUNT, accountId, AuditActionType.APPROVED, request.reviewedBy(), request.remarks(),
                null, null);
        return account;
    }

    private void validateTransactionRequest(TransactionCreateRequest request) {
        if (request.amount() == null || request.amount().signum() <= 0) {
            throw new InvalidParameterException("Transaction amount must be greater than zero");
        }

        if (request.transactionType() == TransactionType.DEPOSIT && request.toAccountId() == null) {
            throw new InvalidParameterException("Deposit requires toAccountId");
        }

        if (request.transactionType() == TransactionType.WITHDRAWAL && request.fromAccountId() == null) {
            throw new InvalidParameterException("Withdrawal requires fromAccountId");
        }

        if (request.transactionType() == TransactionType.TRANSFER
                && (request.fromAccountId() == null
                        || (request.toAccountId() == null && request.toAccountNumber() == null))) {
            throw new InvalidParameterException(
                    "Transfer requires fromAccountId and either toAccountId or toAccountNumber");
        }
    }

    private void applyTransaction(TransactionRequest transaction) {
        BigDecimal amount = transaction.getAmount();

        switch (transaction.getTransactionType()) {
            case DEPOSIT -> {
                Account toAccount = accountRepository.findByIdOptional(transaction.getToAccountId())
                        .orElseThrow(() -> new RecordNotFoundException("Destination account not found"));
                toAccount.setAvailableBalance(toAccount.getAvailableBalance().add(amount));
                toAccount.setLedgerBalance(toAccount.getLedgerBalance().add(amount));
                accountRepository.save(toAccount);
            }
            case WITHDRAWAL -> {
                Account fromAccount = accountRepository.findByIdOptional(transaction.getFromAccountId())
                        .orElseThrow(() -> new RecordNotFoundException("Source account not found"));
                ensureSufficientBalance(fromAccount, amount);
                fromAccount.setAvailableBalance(fromAccount.getAvailableBalance().subtract(amount));
                fromAccount.setLedgerBalance(fromAccount.getLedgerBalance().subtract(amount));
                accountRepository.save(fromAccount);
            }
            case TRANSFER -> {
                Account fromAccount = accountRepository.findByIdOptional(transaction.getFromAccountId())
                        .orElseThrow(() -> new RecordNotFoundException("Source account not found"));
                Account toAccount = accountRepository.findByIdOptional(transaction.getToAccountId())
                        .orElseThrow(() -> new RecordNotFoundException("Destination account not found"));
                ensureSufficientBalance(fromAccount, amount);
                fromAccount.setAvailableBalance(fromAccount.getAvailableBalance().subtract(amount));
                fromAccount.setLedgerBalance(fromAccount.getLedgerBalance().subtract(amount));
                toAccount.setAvailableBalance(toAccount.getAvailableBalance().add(amount));
                toAccount.setLedgerBalance(toAccount.getLedgerBalance().add(amount));
                accountRepository.save(fromAccount);
                accountRepository.save(toAccount);
            }
        }
    }

    private void ensureSufficientBalance(Account account, BigDecimal amount) {
        if (account.getAvailableBalance() == null || account.getAvailableBalance().compareTo(amount) < 0) {
            throw new InvalidParameterException("Insufficient balance");
        }
    }

    private void audit(AuditEntityType entityType, Long entityId, AuditActionType actionType, Long performedBy,
            String remarks, String previousValue, String newValue) {
        accountAuditLogRepository.save(AccountAuditLog.builder()
                .entityType(entityType)
                .entityId(entityId)
                .actionType(actionType)
                .performedBy(performedBy)
                .remarks(remarks)
                .previousValue(previousValue)
                .newValue(newValue)
                .createdAt(LocalDateTime.now())
                .build());
    }
}