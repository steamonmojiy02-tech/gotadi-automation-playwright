package com.gotadi.tests;

import com.gotadi.base.BaseTest;
import com.gotadi.utils.I18n;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Job auth-setup chạy trước để đăng nhập và lưu target/auth/gotadi-auth-<lang>.json.
 * Đọc tài khoản từ biến môi trường GOTADI_TEST_USER / GOTADI_TEST_PASS (không commit secret).
 */
public class AuthSetupTest extends BaseTest {

    @Test
    public void createAuthenticatedSession() {
        String lang = I18n.getLang();
        String user = System.getenv("GOTADI_TEST_USER");
        String pass = System.getenv("GOTADI_TEST_PASS");

        if (user == null || user.isBlank() || pass == null || pass.isBlank()) {
            throw new SkipException("Thiếu biến môi trường GOTADI_TEST_USER / GOTADI_TEST_PASS");
        }

        getPage().navigate(I18n.get("home.url"));
        // Thực hiện thao tác đăng nhập trên UI Gotadi thật ở đây trước khi lưu session:
        authSessionManager.saveSession(getContext(), lang);
    }
}
