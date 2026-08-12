package com.company.accountmanagement.util;

public final class ResponseCode {

    private ResponseCode() {
    }

    public static final String SUCCESS = "0";
    public static final String NO_DATA_IN_CACHE = "2";
    public static final String PENDING_OR_DUPLICATE = "4";
    public static final String INVALID_PARAMETER = "400";
    public static final String UNAUTHORIZED = "401";
    public static final String INTERNAL_SERVER_ERROR = "500";

    public static final String MSG_SUCCESS = "SUCCESS";
    public static final String MSG_INTERNAL_SERVER_ERROR = "Internal Server Error";
    public static final String MSG_INVALID_PARAMETER = "Invalid parameters";
    public static final String MSG_UNAUTHORIZED = "Authorization failure";
    public static final String MSG_NO_DATA = "No Data found in Cache";
    public static final String MSG_PENDING_OR_DUPLICATE = "Pending Authorization Found / Duplicate Data";
}
