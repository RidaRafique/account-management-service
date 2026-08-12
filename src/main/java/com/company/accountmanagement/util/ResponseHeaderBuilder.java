package com.company.accountmanagement.util;

import com.company.accountmanagement.dto.ResponseHeader;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@ApplicationScoped
public class ResponseHeaderBuilder {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
            .withZone(ZoneOffset.UTC);

    public ResponseHeader success(String requestId) {
        return build(requestId, ResponseCode.SUCCESS, ResponseCode.MSG_SUCCESS);
    }

    public ResponseHeader failure(String requestId) {
        return build(requestId, ResponseCode.INTERNAL_SERVER_ERROR, ResponseCode.MSG_INTERNAL_SERVER_ERROR);
    }

    public ResponseHeader invalidParameter(String requestId) {
        return build(requestId, ResponseCode.INVALID_PARAMETER, ResponseCode.MSG_INVALID_PARAMETER);
    }

    public ResponseHeader unauthorized(String requestId) {
        return build(requestId, ResponseCode.UNAUTHORIZED, ResponseCode.MSG_UNAUTHORIZED);
    }

    public ResponseHeader pendingOrDuplicate(String requestId) {
        return build(requestId, ResponseCode.PENDING_OR_DUPLICATE, ResponseCode.MSG_PENDING_OR_DUPLICATE);
    }

    public ResponseHeader noDataInCache(String requestId) {
        return build(requestId, ResponseCode.NO_DATA_IN_CACHE, ResponseCode.MSG_NO_DATA);
    }

    public ResponseHeader build(String requestId, String responseCode, String responseMessage) {
        return ResponseHeader.builder()
                .requestReferenceId(requestId)
                .responseReferenceId(generateResponseReferenceId())
                .responseDateTime(ISO_FORMATTER.format(Instant.now()))
                .responseCode(responseCode)
                .responseMessage(responseMessage)
                .build();
    }

    private String generateResponseReferenceId() {
        String hex = Long.toHexString(Instant.now().toEpochMilli());
        if (hex.length() >= 14) {
            return hex.substring(hex.length() - 14);
        }
        StringBuilder padded = new StringBuilder(hex);
        while (padded.length() < 14) {
            padded.append("0");
        }
        return padded.toString();
    }
}
