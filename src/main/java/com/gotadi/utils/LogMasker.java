package com.gotadi.utils;

/**
 * Che dữ liệu cá nhân nhạy cảm (email, số điện thoại, họ tên) trước khi ghi log hoặc đính kèm báo cáo.
 */
public class LogMasker {
    private LogMasker() {
    }

    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "***";
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 1) {
            return "***" + (atIndex >= 0 ? email.substring(atIndex) : "");
        }
        return email.charAt(0) + "***" + email.substring(atIndex);
    }

    public static String maskPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return "***";
        }
        String digits = phone.trim();
        if (digits.length() <= 4) {
            return "****";
        }
        return "*".repeat(digits.length() - 3) + digits.substring(digits.length() - 3);
    }

    public static String maskName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "***";
        }
        String trimmed = fullName.trim();
        if (trimmed.length() <= 2) {
            return trimmed.charAt(0) + "*";
        }
        return trimmed.substring(0, 1) + "***" + trimmed.substring(trimmed.length() - 1);
    }
}
