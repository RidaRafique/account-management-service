package com.company.accountmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseHeader {

    private String requestReferenceId; // echoed from the request's requestId param
    private String responseReferenceId; // hex of current epoch millis, length 14
    private String responseDateTime; // ISO-8601 UTC, e.g. 2026-07-08T10:16:58Z
    private String responseCode; // 0=Success, 2=No data, 4=Pending/Duplicate, 400=Invalid params,
                                 // 401=Unauthorized, 500=Internal Server Error
    private String responseMessage; // SUCCESS / Internal Server Error / etc.
}
