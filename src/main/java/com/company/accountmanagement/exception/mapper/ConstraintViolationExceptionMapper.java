package com.company.accountmanagement.exception.mapper;

import com.company.accountmanagement.dto.ResponseWrapper;
import com.company.accountmanagement.util.ResponseHeaderBuilder;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Inject
    ResponseHeaderBuilder headerBuilder;

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        ResponseWrapper<Object> body = ResponseWrapper.builder()
                .responseHeader(headerBuilder.invalidParameter(ExceptionMapperSupport.requestId(uriInfo)))
                .responseDetails(null)
                .build();
        return Response.status(Response.Status.BAD_REQUEST).entity(body).build();
    }
}
