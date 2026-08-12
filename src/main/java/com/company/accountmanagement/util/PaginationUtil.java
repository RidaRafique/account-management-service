package com.company.accountmanagement.util;

public final class PaginationUtil {

    private PaginationUtil() {
    }

    public record PageSpec(int page, int size, String sortField) {
    }

    public static PageSpec toPageSpec(Integer recordFrom, Integer recordTo, String sortField) {
        int from = (recordFrom == null || recordFrom < 0) ? 0 : recordFrom;
        int to = (recordTo == null || recordTo <= from) ? from + 10 : recordTo;
        int pageSize = Math.max(to - from, 1);
        int page = from / pageSize;
        return new PageSpec(page, pageSize, sortField);
    }
}
