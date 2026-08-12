package com.company.accountmanagement.controller;

import com.company.accountmanagement.dto.ResponseWrapper;
import com.company.accountmanagement.dto.banking.ReviewDecisionRequest;
import com.company.accountmanagement.entity.Account;
import com.company.accountmanagement.entity.AppUser;
import com.company.accountmanagement.entity.ClientProfile;
import com.company.accountmanagement.entity.EmployeeProfile;
import com.company.accountmanagement.entity.TransactionRequest;
import com.company.accountmanagement.service.BankingWorkflowService;
import com.company.accountmanagement.util.ResponseHeaderBuilder;
import com.company.accountmanagement.util.RoleGuard;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.Map;

@Path("/v1/employees")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EmployeeController {

    private final BankingWorkflowService bankingWorkflowService;
    private final ResponseHeaderBuilder headerBuilder;

    @Inject
    public EmployeeController(BankingWorkflowService bankingWorkflowService, ResponseHeaderBuilder headerBuilder) {
        this.bankingWorkflowService = bankingWorkflowService;
        this.headerBuilder = headerBuilder;
    }

    @GET
    @Path("/profile")
    public ResponseWrapper<Map<String, Object>> myProfile(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @QueryParam("userId") Long userId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "EMPLOYEE");
        Long resolvedUserId = request.getAttribute("jwtUserId") != null
                ? (Long) request.getAttribute("jwtUserId")
                : userId;
        Map<String, Object> profile = bankingWorkflowService.getMyProfile(resolvedUserId);
        return ResponseWrapper.<Map<String, Object>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(profile)
                .build();
    }

    @GET
    @Path("/{employeeId}")
    public ResponseWrapper<EmployeeProfile> getEmployee(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("employeeId") Long employeeId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "EMPLOYEE", "ADMIN");
        EmployeeProfile profile = bankingWorkflowService.getEmployeeById(employeeId);
        return ResponseWrapper.<EmployeeProfile>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(profile)
                .build();
    }

    @GET
    @Path("/clients/{clientId}")
    public ResponseWrapper<ClientProfile> getClient(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("clientId") Long clientId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "EMPLOYEE", "ADMIN");
        ClientProfile profile = bankingWorkflowService.getClientProfile(clientId);
        return ResponseWrapper.<ClientProfile>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(profile)
                .build();
    }

    @POST
    @Path("/deactivation-requests")
    public ResponseWrapper<AppUser> requestDeactivation(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @QueryParam("employeeId") Long employeeId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "EMPLOYEE");
        Long resolvedId = request.getAttribute("jwtUserId") != null
                ? (Long) request.getAttribute("jwtUserId")
                : employeeId;
        AppUser user = bankingWorkflowService.requestEmployeeDeactivation(resolvedId);
        return ResponseWrapper.<AppUser>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(user)
                .build();
    }

    @GET
    @Path("/deactivation-requests")
    public ResponseWrapper<List<Map<String, Object>>> pendingDeactivationRequests(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @QueryParam("status") String status,
            @QueryParam("type") String type, @Context HttpServletRequest request) {
        RoleGuard.require(request, "EMPLOYEE", "ADMIN");
        if (!"PENDING".equalsIgnoreCase(status)) {
            return ResponseWrapper.<List<Map<String, Object>>>builder()
                    .responseHeader(headerBuilder.success(requestId))
                    .responseDetails(List.of())
                    .build();
        }
        if ("CLIENT".equalsIgnoreCase(type)) {
            List<Map<String, Object>> clients = bankingWorkflowService.getPendingDeactivationClients();
            return ResponseWrapper.<List<Map<String, Object>>>builder()
                    .responseHeader(headerBuilder.success(requestId))
                    .responseDetails(clients)
                    .build();
        }
        if ("ACCOUNT".equalsIgnoreCase(type)) {
            List<Map<String, Object>> accounts = bankingWorkflowService.getPendingDeactivationAccounts();
            return ResponseWrapper.<List<Map<String, Object>>>builder()
                    .responseHeader(headerBuilder.success(requestId))
                    .responseDetails(accounts)
                    .build();
        }
        return ResponseWrapper.<List<Map<String, Object>>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(List.of())
                .build();
    }

    @PUT
    @Path("/clients/{clientId}/deactivation")
    public ResponseWrapper<AppUser> approveClientDeactivation(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("clientId") Long clientId,
            @Valid ReviewDecisionRequest request, @Context HttpServletRequest httpRequest) {
        RoleGuard.require(httpRequest, "EMPLOYEE", "ADMIN");
        AppUser user = bankingWorkflowService.approveClientDeactivation(clientId, request);
        return ResponseWrapper.<AppUser>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(user)
                .build();
    }

    @PUT
    @Path("/accounts/{accountId}/deactivation")
    public ResponseWrapper<Account> approveAccountDeactivation(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("accountId") Long accountId,
            @Valid ReviewDecisionRequest request, @Context HttpServletRequest httpRequest) {
        RoleGuard.require(httpRequest, "EMPLOYEE", "ADMIN");
        Account account = bankingWorkflowService.approveAccountDeactivation(accountId, request);
        return ResponseWrapper.<Account>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(account)
                .build();
    }

    @GET
    @Path("/clients")
    public ResponseWrapper<List<ClientProfile>> allClients(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @QueryParam("status") String status, @Context HttpServletRequest request) {
        RoleGuard.require(request, "EMPLOYEE", "ADMIN");
        if ("PENDING".equalsIgnoreCase(status)) {
            List<ClientProfile> clients = bankingWorkflowService.getPendingClientRegistrations();
            return ResponseWrapper.<List<ClientProfile>>builder()
                    .responseHeader(headerBuilder.success(requestId))
                    .responseDetails(clients)
                    .build();
        }
        List<ClientProfile> clients = bankingWorkflowService.getAllClients();
        return ResponseWrapper.<List<ClientProfile>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(clients)
                .build();
    }

    @PUT
    @Path("/clients/{clientId}/registration")
    public ResponseWrapper<ClientProfile> decideClientRegistration(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("clientId") Long clientId,
            @Valid ReviewDecisionRequest request, @Context HttpServletRequest httpRequest) {
        RoleGuard.require(httpRequest, "EMPLOYEE", "ADMIN");
        ClientProfile profile = bankingWorkflowService.reviewClientRegistration(clientId, request);
        return ResponseWrapper.<ClientProfile>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(profile)
                .build();
    }

    @GET
    @Path("/clients/{clientId}/accounts")
    public ResponseWrapper<List<Account>> clientAccounts(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("clientId") Long clientId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "EMPLOYEE", "ADMIN");
        List<Account> accounts = bankingWorkflowService.getClientAccounts(clientId);
        return ResponseWrapper.<List<Account>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(accounts)
                .build();
    }

    @GET
    @Path("/accounts")
    public ResponseWrapper<List<Account>> pendingAccounts(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @QueryParam("status") String status, @Context HttpServletRequest request) {
        RoleGuard.require(request, "EMPLOYEE", "ADMIN");
        if ("PENDING".equalsIgnoreCase(status)) {
            List<Account> accounts = bankingWorkflowService.getPendingAccounts();
            return ResponseWrapper.<List<Account>>builder()
                    .responseHeader(headerBuilder.success(requestId))
                    .responseDetails(accounts)
                    .build();
        }
        return ResponseWrapper.<List<Account>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(List.of())
                .build();
    }

    @PUT
    @Path("/accounts/{accountId}/registration")
    public ResponseWrapper<Account> decideAccount(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("accountId") Long accountId,
            @Valid ReviewDecisionRequest request, @Context HttpServletRequest httpRequest) {
        RoleGuard.require(httpRequest, "EMPLOYEE", "ADMIN");
        Account account = bankingWorkflowService.reviewAccountCreation(accountId, request);
        return ResponseWrapper.<Account>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(account)
                .build();
    }

    @PUT
    @Path("/transactions/{transactionId}")
    public ResponseWrapper<TransactionRequest> decideTransaction(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("transactionId") Long transactionId,
            @Valid ReviewDecisionRequest request, @Context HttpServletRequest httpRequest) {
        RoleGuard.require(httpRequest, "EMPLOYEE", "ADMIN");
        TransactionRequest transaction = bankingWorkflowService.verifyTransaction(transactionId, request);
        return ResponseWrapper.<TransactionRequest>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(transaction)
                .build();
    }

    @GET
    @Path("/transactions")
    public ResponseWrapper<List<TransactionRequest>> pendingTransactions(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @QueryParam("status") String status, @Context HttpServletRequest request) {
        RoleGuard.require(request, "EMPLOYEE", "ADMIN");
        if ("PENDING".equalsIgnoreCase(status)) {
            List<TransactionRequest> transactions = bankingWorkflowService.getPendingTransactions();
            return ResponseWrapper.<List<TransactionRequest>>builder()
                    .responseHeader(headerBuilder.success(requestId))
                    .responseDetails(transactions)
                    .build();
        }
        return ResponseWrapper.<List<TransactionRequest>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(List.of())
                .build();
    }

    @GET
    @Path("/statistics")
    public ResponseWrapper<Map<String, Long>> dashboardStats(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "EMPLOYEE", "ADMIN");
        Map<String, Long> stats = Map.of(
                "verifiedClients", bankingWorkflowService.countVerifiedClients(),
                "activeAccounts", bankingWorkflowService.countActiveAccounts(),
                "completedTransactions", bankingWorkflowService.countCompletedTransactions(),
                "totalAccounts", bankingWorkflowService.countNonPendingAccounts()
        );
        return ResponseWrapper.<Map<String, Long>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(stats)
                .build();
    }
}
