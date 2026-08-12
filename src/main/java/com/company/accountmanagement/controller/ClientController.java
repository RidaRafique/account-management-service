package com.company.accountmanagement.controller;

import com.company.accountmanagement.dto.ResponseWrapper;
import com.company.accountmanagement.dto.banking.ClientAccountRequest;
import com.company.accountmanagement.dto.banking.TransactionCreateRequest;
import com.company.accountmanagement.entity.Account;
import com.company.accountmanagement.entity.AppUser;
import com.company.accountmanagement.entity.ClientProfile;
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

@Path("/v1/clients")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClientController {

        private final BankingWorkflowService bankingWorkflowService;
        private final ResponseHeaderBuilder headerBuilder;

        @Inject
        public ClientController(BankingWorkflowService bankingWorkflowService, ResponseHeaderBuilder headerBuilder) {
                this.bankingWorkflowService = bankingWorkflowService;
                this.headerBuilder = headerBuilder;
        }

        @GET
        @Path("/profile")
        public ResponseWrapper<Map<String, Object>> myProfile(@QueryParam("requestId") String requestId,
                        @QueryParam("channelId") String channelId,
                        @QueryParam("userId") Long userId, @Context HttpServletRequest request) {
                RoleGuard.require(request, "CLIENT");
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
        @Path("/{clientId}")
        public ResponseWrapper<ClientProfile> getClient(@QueryParam("requestId") String requestId,
                        @QueryParam("channelId") String channelId,
                        @PathParam("clientId") Long clientId, @Context HttpServletRequest request) {
                RoleGuard.require(request, "CLIENT", "EMPLOYEE", "ADMIN");
                ClientProfile profile = bankingWorkflowService.getClientProfile(clientId);
                return ResponseWrapper.<ClientProfile>builder()
                                .responseHeader(headerBuilder.success(requestId))
                                .responseDetails(profile)
                                .build();
        }

        @POST
        @Path("/transactions")
        public ResponseWrapper<TransactionRequest> requestTransaction(@QueryParam("requestId") String requestId,
                        @QueryParam("channelId") String channelId,
                        @Valid TransactionCreateRequest request, @Context HttpServletRequest httpRequest) {
                RoleGuard.require(httpRequest, "CLIENT");
                TransactionRequest transaction = bankingWorkflowService.createTransactionRequest(request);
                return ResponseWrapper.<TransactionRequest>builder()
                                .responseHeader(headerBuilder.success(requestId))
                                .responseDetails(transaction)
                                .build();
        }

        @POST
        @Path("/accounts")
        public ResponseWrapper<Account> requestAccount(@QueryParam("requestId") String requestId,
                        @QueryParam("channelId") String channelId,
                        @Valid ClientAccountRequest request, @Context HttpServletRequest httpRequest) {
                RoleGuard.require(httpRequest, "CLIENT");
                Account account = bankingWorkflowService.requestAccountOpening(request);
                return ResponseWrapper.<Account>builder()
                                .responseHeader(headerBuilder.success(requestId))
                                .responseDetails(account)
                                .build();
        }

        @GET
        @Path("/{clientId}/accounts")
        public ResponseWrapper<List<Account>> accounts(@QueryParam("requestId") String requestId,
                        @QueryParam("channelId") String channelId,
                        @PathParam("clientId") Long clientId, @Context HttpServletRequest request) {
                RoleGuard.require(request, "CLIENT", "EMPLOYEE", "ADMIN");
                List<Account> accountList = bankingWorkflowService.getClientAccounts(clientId);
                return ResponseWrapper.<List<Account>>builder()
                                .responseHeader(headerBuilder.success(requestId))
                                .responseDetails(accountList)
                                .build();
        }

        @PUT
        @Path("/accounts/{accountId}")
        public ResponseWrapper<Account> deactivateAccount(@QueryParam("requestId") String requestId,
                        @QueryParam("channelId") String channelId,
                        @PathParam("accountId") Long accountId,
                        @QueryParam("clientId") Long clientId, @Context HttpServletRequest request) {
                RoleGuard.require(request, "CLIENT");
                Long resolvedClientId = request.getAttribute("jwtUserId") != null
                                ? (Long) request.getAttribute("jwtUserId")
                                : clientId;
                Account account = bankingWorkflowService.deactivateAccount(accountId, resolvedClientId);
                return ResponseWrapper.<Account>builder()
                                .responseHeader(headerBuilder.success(requestId))
                                .responseDetails(account)
                                .build();
        }

        @POST
        @Path("/deactivation-requests")
        public ResponseWrapper<AppUser> requestDeactivation(@QueryParam("requestId") String requestId,
                        @QueryParam("channelId") String channelId,
                        @QueryParam("clientId") Long clientId, @Context HttpServletRequest request) {
                RoleGuard.require(request, "CLIENT");
                Long resolvedClientId = request.getAttribute("jwtUserId") != null
                                ? (Long) request.getAttribute("jwtUserId")
                                : clientId;
                AppUser user = bankingWorkflowService.requestClientDeactivation(resolvedClientId);
                return ResponseWrapper.<AppUser>builder()
                                .responseHeader(headerBuilder.success(requestId))
                                .responseDetails(user)
                                .build();
        }

        @POST
        @Path("/accounts/{accountId}/deactivation-requests")
        public ResponseWrapper<Account> requestAccountDeactivation(@QueryParam("requestId") String requestId,
                        @QueryParam("channelId") String channelId,
                        @PathParam("accountId") Long accountId,
                        @QueryParam("clientId") Long clientId, @Context HttpServletRequest request) {
                RoleGuard.require(request, "CLIENT");
                Long resolvedClientId = request.getAttribute("jwtUserId") != null
                                ? (Long) request.getAttribute("jwtUserId")
                                : clientId;
                Account account = bankingWorkflowService.requestAccountDeactivation(accountId, resolvedClientId);
                return ResponseWrapper.<Account>builder()
                                .responseHeader(headerBuilder.success(requestId))
                                .responseDetails(account)
                                .build();
        }

        @GET
        @Path("/{clientId}/transactions")
        public ResponseWrapper<List<TransactionRequest>> history(@QueryParam("requestId") String requestId,
                        @QueryParam("channelId") String channelId,
                        @PathParam("clientId") Long clientId, @Context HttpServletRequest request) {
                RoleGuard.require(request, "CLIENT", "EMPLOYEE", "ADMIN");
                List<TransactionRequest> details = bankingWorkflowService.getClientTransactionHistory(clientId);
                return ResponseWrapper.<List<TransactionRequest>>builder()
                                .responseHeader(headerBuilder.success(requestId))
                                .responseDetails(details)
                                .build();
        }

        @GET
        @Path("/{clientId}/transfer-recipients")
        public ResponseWrapper<List<String>> transferRecipients(@QueryParam("requestId") String requestId,
                        @QueryParam("channelId") String channelId,
                        @PathParam("clientId") Long clientId, @Context HttpServletRequest request) {
                RoleGuard.require(request, "CLIENT", "EMPLOYEE", "ADMIN");
                List<String> recipients = bankingWorkflowService.getTransferRecipientHistory(clientId);
                return ResponseWrapper.<List<String>>builder()
                                .responseHeader(headerBuilder.success(requestId))
                                .responseDetails(recipients)
                                .build();
        }
}
