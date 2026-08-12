package com.company.accountmanagement.controller;

import com.company.accountmanagement.dto.ResponseWrapper;
import com.company.accountmanagement.dto.banking.ClientRegisterRequest;
import com.company.accountmanagement.dto.banking.EmployeeCreateRequest;
import com.company.accountmanagement.dto.banking.LoginRequest;
import com.company.accountmanagement.entity.ClientProfile;
import com.company.accountmanagement.entity.EmployeeProfile;
import com.company.accountmanagement.service.BankingWorkflowService;
import com.company.accountmanagement.util.ResponseHeaderBuilder;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.Map;

@Path("/v1/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthController {

    private final BankingWorkflowService bankingWorkflowService;
    private final ResponseHeaderBuilder headerBuilder;

    @Inject
    public AuthController(BankingWorkflowService bankingWorkflowService, ResponseHeaderBuilder headerBuilder) {
        this.bankingWorkflowService = bankingWorkflowService;
        this.headerBuilder = headerBuilder;
    }

    @POST
    @Path("/login")
    public ResponseWrapper<Map<String, Object>> login(@QueryParam("requestId") String requestId,
                                                      @QueryParam("channelId") String channelId,
                                                      @Valid LoginRequest request) {
        Map<String, Object> details = bankingWorkflowService.login(request);
        return ResponseWrapper.<Map<String, Object>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(details)
                .build();
    }

    @POST
    @Path("/register/client")
    public ResponseWrapper<ClientProfile> register(@QueryParam("requestId") String requestId,
                                                   @QueryParam("channelId") String channelId,
                                                   @Valid ClientRegisterRequest request) {
        ClientProfile profile = bankingWorkflowService.registerClient(request);
        return ResponseWrapper.<ClientProfile>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(profile)
                .build();
    }

    @POST
    @Path("/register/employee")
    public ResponseWrapper<EmployeeProfile> registerEmployee(@QueryParam("requestId") String requestId,
                                                             @QueryParam("channelId") String channelId,
                                                             @Valid EmployeeCreateRequest request) {
        EmployeeProfile profile = bankingWorkflowService.createEmployee(request);
        return ResponseWrapper.<EmployeeProfile>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(profile)
                .build();
    }
}
