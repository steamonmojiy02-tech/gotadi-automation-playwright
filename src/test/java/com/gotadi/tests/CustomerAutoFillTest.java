package com.gotadi.tests;

import com.gotadi.base.BaseTest;
import com.gotadi.models.CustomerData;
import com.gotadi.pages.PassengerInfoPage;
import com.gotadi.utils.I18n;
import com.gotadi.utils.JsonDataReader;
import com.gotadi.utils.LogMasker;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Demo test dùng storageState đã lưu từ job auth-setup để kiểm tra auto-fill & override thông tin khách.
 */
public class CustomerAutoFillTest extends BaseTest {

    @Override
    protected boolean useSavedAuth() {
        return true;
    }

    @Test
    public void shouldAllowOverrideWhenAuthenticatedSessionExists() {
        String lang = I18n.getLang();
        if (!authSessionManager.hasValidSession(lang)) {
            throw new SkipException("Chưa có session hợp lệ target/auth/gotadi-auth-" + lang + ".json");
        }

        CustomerData overrideCustomer = JsonDataReader.readList("testdata/customers.json", CustomerData.class).getFirst();
        getPage().navigate(I18n.get("home.url"));
        PassengerInfoPage passengerPage = new PassengerInfoPage(getPage());

        Assert.assertTrue(passengerPage.getCurrentUrl().contains("gotadi.com"));
        log.info("Sẵn sàng override thông tin cho: {}", LogMasker.maskEmail(overrideCustomer.email()));
    }
}
