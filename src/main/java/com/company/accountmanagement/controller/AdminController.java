package com.company.accountmanagement.controller;

import com.company.accountmanagement.dto.ResponseWrapper;
import com.company.accountmanagement.dto.banking.DirectDeactivationRequest;
import com.company.accountmanagement.dto.banking.ReviewDecisionRequest;
import com.company.accountmanagement.entity.Account;
import com.company.accountmanagement.entity.AppUser;
import com.company.accountmanagement.entity.ClientProfile;
import com.company.accountmanagement.entity.EmployeeProfile;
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

@Path("/v1/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AdminController {

    private final BankingWorkflowService bankingWorkflowService;
    private final ResponseHeaderBuilder headerBuilder;

    @Inject
    public AdminController(BankingWorkflowService bankingWorkflowService, ResponseHeaderBuilder headerBuilder) {
        this.bankingWorkflowService = bankingWorkflowService;
        this.headerBuilder = headerBuilder;
    }

    @GET
    @Path("/profile")
    public ResponseWrapper<Map<String, Object>> myProfile(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @QueryParam("userId") Long userId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "ADMIN");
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
    @Path("/clients/{clientId}")
    public ResponseWrapper<ClientProfile> getClient(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("clientId") Long clientId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "ADMIN");
        ClientProfile profile = bankingWorkflowService.getClientProfile(clientId);
        return ResponseWrapper.<ClientProfile>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(profile)
                .build();
    }

    @GET
    @Path("/employees")
    public ResponseWrapper<List<EmployeeProfile>> listEmployees(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @QueryParam("status") String status, @Context HttpServletRequest request) {
        RoleGuard.require(request, "ADMIN");
        List<EmployeeProfile> employees = "PENDING".equalsIgnoreCase(status)
                ? bankingWorkflowService.getPendingEmployeeRegistrations()
                : bankingWorkflowService.listEmployees();
        return ResponseWrapper.<List<EmployeeProfile>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(employees)
                .build();
    }

    @PUT
    @Path("/employees/{employeeId}/registration")
    public ResponseWrapper<EmployeeProfile> decideEmployee(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("employeeId") Long employeeId,
            @Valid ReviewDecisionRequest request, @Context HttpServletRequest httpRequest) {
        RoleGuard.require(httpRequest, "ADMIN");
        EmployeeProfile profile = bankingWorkflowService.reviewEmployeeRegistration(employeeId, request);
        return ResponseWrapper.<EmployeeProfile>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(profile)
                .build();
    }

    @PUT
    @Path("/employees/{employeeId}/deactivation")
    public ResponseWrapper<AppUser> deactivateEmployee(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("employeeId") Long employeeId,
            @Valid DirectDeactivationRequest request, @Context HttpServletRequest httpRequest) {
        RoleGuard.require(httpRequest, "ADMIN");
        AppUser user = bankingWorkflowService.deactivateEmployeeDirectly(employeeId, request);
        return ResponseWrapper.<AppUser>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(user)
                .build();
    }

    @GET
    @Path("/employees/{employeeId}")
    public ResponseWrapper<Map<String, Object>> getEmployee(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("employeeId") Long employeeId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "ADMIN");
        Map<String, Object> profile = bankingWorkflowService.getEmployeeProfile(employeeId);
        return ResponseWrapper.<Map<String, Object>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(profile)
                .build();
    }

    @GET
    @Path("/clients")
    public ResponseWrapper<List<ClientProfile>> listClients(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "ADMIN");
        List<ClientProfile> clients = bankingWorkflowService.getAllClients();
        return ResponseWrapper.<List<ClientProfile>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(clients)
                .build();
    }

    @PUT
    @Path("/clients/{clientId}/deactivation")
    public ResponseWrapper<ClientProfile> deactivateClient(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("clientId") Long clientId,
            @Valid DirectDeactivationRequest request, @Context HttpServletRequest httpRequest) {
        RoleGuard.require(httpRequest, "ADMIN");
        ClientProfile profile = bankingWorkflowService.deactivateClientDirectly(clientId, request);
        return ResponseWrapper.<ClientProfile>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(profile)
                .build();
    }

    @PUT
    @Path("/accounts/{accountId}/deactivation")
    public ResponseWrapper<Account> deactivateAccount(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("accountId") Long accountId,
            @Valid DirectDeactivationRequest request, @Context HttpServletRequest httpRequest) {
        RoleGuard.require(httpRequest, "ADMIN");
        Account account = bankingWorkflowService.deactivateAccountDirectly(accountId, request);
        return ResponseWrapper.<Account>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(account)
                .build();
    }

    @GET
    @Path("/deactivation-requests")
    public ResponseWrapper<List<Map<String, Object>>> pendingEmployeeDeactivations(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @QueryParam("status") String status, @Context HttpServletRequest request) {
        RoleGuard.require(request, "ADMIN");
        if ("PENDING".equalsIgnoreCase(status)) {
            List<Map<String, Object>> employees = bankingWorkflowService.getPendingDeactivationEmployees();
            return ResponseWrapper.<List<Map<String, Object>>>builder()
                    .responseHeader(headerBuilder.success(requestId))
                    .responseDetails(employees)
                    .build();
        }
        return ResponseWrapper.<List<Map<String, Object>>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(List.of())
                .build();
    }

    @PUT
    @Path("/deactivation-requests/employees/{employeeId}")
    public ResponseWrapper<AppUser> approveEmployeeDeactivation(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId,
            @PathParam("employeeId") Long employeeId,
            @Valid ReviewDecisionRequest request, @Context HttpServletRequest httpRequest) {
        RoleGuard.require(httpRequest, "ADMIN");
        AppUser user = bankingWorkflowService.approveEmployeeDeactivation(employeeId, request);
        return ResponseWrapper.<AppUser>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(user)
                .build();
    }

    @GET
    @Path("/statistics")
    public ResponseWrapper<Map<String, Long>> dashboardStats(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId, @Context HttpServletRequest request) {
        RoleGuard.require(request, "ADMIN");
        Map<String, Long> stats = Map.of(
                "activeEmployees", bankingWorkflowService.countActiveEmployees(),
                "verifiedClients", bankingWorkflowService.countVerifiedClients(),
                "activeAccounts", bankingWorkflowService.countActiveAccounts(),
                "totalAccounts", bankingWorkflowService.countNonPendingAccounts()
        );
        return ResponseWrapper.<Map<String, Long>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(stats)
                .build();
    }
}
