package com.company.accountmanagement.exception.mapper;

import com.company.accountmanagement.dto.ResponseWrapper;
import com.company.accountmanagement.exception.RecordNotFoundException;
import com.company.accountmanagement.util.ResponseHeaderBuilder;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class RecordNotFoundExceptionMapper implements ExceptionMapper<RecordNotFoundException> {

    @Inject
    ResponseHeaderBuilder headerBuilder;

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(RecordNotFoundException exception) {
        ResponseWrapper<Object> body = ResponseWrapper.builder()
                .responseHeader(headerBuilder.noDataInCache(ExceptionMapperSupport.requestId(uriInfo)))
                .responseDetails(null)
                .build();
        // Matches the original: 200 OK with a "no data" response code, not a 404.
        return Response.status(Response.Status.OK).entity(body).build();
    }
}
