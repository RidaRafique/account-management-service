package com.company.accountmanagement.exception.mapper;

import com.company.accountmanagement.dto.ResponseWrapper;
import com.company.accountmanagement.exception.InvalidParameterException;
import com.company.accountmanagement.util.ResponseCode;
import com.company.accountmanagement.util.ResponseHeaderBuilder;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidParameterExceptionMapper implements ExceptionMapper<InvalidParameterException> {

    @Inject
    ResponseHeaderBuilder headerBuilder;

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(InvalidParameterException exception) {
        ResponseWrapper<Object> body = ResponseWrapper.builder()
                .responseHeader(headerBuilder.build(
                        ExceptionMapperSupport.requestId(uriInfo),
                        ResponseCode.INVALID_PARAMETER,
                        exception.getMessage()))
                .responseDetails(null)
                .build();
        return Response.status(Response.Status.BAD_REQUEST).entity(body).build();
    }
}
