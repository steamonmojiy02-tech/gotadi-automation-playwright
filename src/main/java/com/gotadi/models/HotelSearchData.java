package com.gotadi.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Dữ liệu tìm kiếm khách sạn (bất biến, đọc từ JSON bằng Jackson).
 * Đồng nhất naming kiểu record: destination(), checkInDate(), checkOutDate().
 */
public record HotelSearchData(
        String destination,
        int checkInOffsetDays,
        int checkOutOffsetDays,
        int rooms,
        int adults,
        int children
) {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @JsonIgnore
    public LocalDate checkInDate() {
        return LocalDate.now(VN_ZONE).plusDays(checkInOffsetDays);
    }

    @JsonIgnore
    public LocalDate checkOutDate() {
        return LocalDate.now(VN_ZONE).plusDays(checkOutOffsetDays);
    }
}
