package com.gotadi.models;

/**
 * Dữ liệu hành khách/liên hệ (bất biến, đọc từ JSON bằng Jackson).
 */
public record CustomerData(
        String fullName,
        String email,
        String phone,
        String gender,
        String nationality
) {
}
