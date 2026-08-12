package com.company.accountmanagement.exception.mapper;

import jakarta.ws.rs.core.UriInfo;

final class ExceptionMapperSupport {

    private ExceptionMapperSupport() {
    }

    static String requestId(UriInfo uriInfo) {
        String rid = uriInfo.getQueryParameters().getFirst("requestId");
        return rid != null ? rid : "";
    }
}
