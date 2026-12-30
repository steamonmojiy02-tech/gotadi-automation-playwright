package com.gotadi.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Dữ liệu tìm kiếm chuyến bay (bất biến, đọc từ JSON bằng Jackson).
 * Đồng nhất naming kiểu record: from(), to(), departureDate(), returnDate().
 */
public record FlightSearchData(
        String from,
        String to,
        boolean oneWay,
        int departureOffsetDays,
        int returnOffsetDays,
        int adults,
        int children,
        int infants,
        String preferredAirline,
        String sortBy,
        String otherSortOption
) {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @JsonIgnore
    public LocalDate departureDate() {
        return LocalDate.now(VN_ZONE).plusDays(departureOffsetDays);
    }

    @JsonIgnore
    public LocalDate returnDate() {
        if (oneWay) {
            return null;
        }
        return LocalDate.now(VN_ZONE).plusDays(returnOffsetDays);
    }
}
