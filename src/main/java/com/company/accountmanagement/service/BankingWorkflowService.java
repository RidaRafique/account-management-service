package com.company.accountmanagement.service;

import com.company.accountmanagement.dto.banking.ClientAccountRequest;
import com.company.accountmanagement.dto.banking.ClientRegisterRequest;
import com.company.accountmanagement.dto.banking.DirectDeactivationRequest;
import com.company.accountmanagement.dto.banking.EmployeeCreateRequest;
import com.company.accountmanagement.dto.banking.LoginRequest;
import com.company.accountmanagement.dto.banking.ReviewDecisionRequest;
import com.company.accountmanagement.dto.banking.TransactionCreateRequest;
import com.company.accountmanagement.entity.Account;
import com.company.accountmanagement.entity.AppUser;
import com.company.accountmanagement.entity.Branch;
import com.company.accountmanagement.entity.ClientProfile;
import com.company.accountmanagement.entity.EmployeeProfile;
import com.company.accountmanagement.entity.TransactionRequest;

import java.util.List;
import java.util.Map;

public interface BankingWorkflowService {

    List<Branch> getBranches();

    ClientProfile registerClient(ClientRegisterRequest request);

    Map<String, Object> login(LoginRequest request);

    ClientProfile getClientProfile(Long clientId);

    EmployeeProfile getEmployeeById(Long employeeId);

    Map<String, Object> getMyProfile(Long userId);

    TransactionRequest createTransactionRequest(TransactionCreateRequest request);

    List<TransactionRequest> getClientTransactionHistory(Long clientId);

    List<String> getTransferRecipientHistory(Long clientId);

    Account requestAccountOpening(ClientAccountRequest request);

    List<Account> getClientAccounts(Long clientId);

    List<Account> getPendingAccounts();

    TransactionRequest verifyTransaction(Long transactionId, ReviewDecisionRequest request);

    EmployeeProfile createEmployee(EmployeeCreateRequest request);

    List<EmployeeProfile> listEmployees();

    List<EmployeeProfile> getPendingEmployeeRegistrations();

    EmployeeProfile reviewEmployeeRegistration(Long employeeId, ReviewDecisionRequest request);

    Map<String, Object> getEmployeeProfile(Long employeeId);

    List<ClientProfile> getAllClients();

    List<ClientProfile> getPendingClientRegistrations();

    ClientProfile reviewClientRegistration(Long clientId, ReviewDecisionRequest request);

    Account reviewAccountCreation(Long accountId, ReviewDecisionRequest request);

    List<TransactionRequest> getPendingTransactions();

    long countActiveEmployees();

    long countVerifiedClients();

    long countActiveAccounts();

    long countNonPendingAccounts();

    long countCompletedTransactions();

    AppUser deactivateEmployee(Long employeeId);

    AppUser deactivateClient(Long clientId);

    Account deactivateAccount(Long accountId, Long requestingClientId);

    AppUser deactivateEmployeeDirectly(Long employeeId, DirectDeactivationRequest request);

    ClientProfile deactivateClientDirectly(Long clientId, DirectDeactivationRequest request);

    Account deactivateAccountDirectly(Long accountId, DirectDeactivationRequest request);

    AppUser requestEmployeeDeactivation(Long employeeId);

    AppUser requestClientDeactivation(Long clientId);

    Account requestAccountDeactivation(Long accountId, Long requestingClientId);

    List<Map<String, Object>> getPendingDeactivationEmployees();

    List<Map<String, Object>> getPendingDeactivationClients();

    List<Map<String, Object>> getPendingDeactivationAccounts();

    AppUser approveEmployeeDeactivation(Long employeeId, ReviewDecisionRequest request);

    AppUser approveClientDeactivation(Long clientId, ReviewDecisionRequest request);

    Account approveAccountDeactivation(Long accountId, ReviewDecisionRequest request);
}