package com.company.accountmanagement.controller;

import com.company.accountmanagement.dto.ResponseWrapper;
import com.company.accountmanagement.entity.Branch;
import com.company.accountmanagement.service.BankingWorkflowService;
import com.company.accountmanagement.util.ResponseHeaderBuilder;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@Path("/v1/branches")
@Produces(MediaType.APPLICATION_JSON)
public class BranchController {

    private final BankingWorkflowService bankingWorkflowService;
    private final ResponseHeaderBuilder headerBuilder;

    @Inject
    public BranchController(BankingWorkflowService bankingWorkflowService, ResponseHeaderBuilder headerBuilder) {
        this.bankingWorkflowService = bankingWorkflowService;
        this.headerBuilder = headerBuilder;
    }

    @GET
    public ResponseWrapper<List<Branch>> branches(@QueryParam("requestId") String requestId,
            @QueryParam("channelId") String channelId, @Context HttpServletRequest request) {
        List<Branch> branches = bankingWorkflowService.getBranches();
        return ResponseWrapper.<List<Branch>>builder()
                .responseHeader(headerBuilder.success(requestId))
                .responseDetails(branches)
                .build();
    }
}