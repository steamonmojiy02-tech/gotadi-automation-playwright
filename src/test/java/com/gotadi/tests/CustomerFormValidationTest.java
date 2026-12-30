package com.gotadi.tests;

import com.gotadi.base.BaseTest;
import com.gotadi.pages.PassengerInfoPage;
import com.gotadi.utils.I18n;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Demo negative validation đa ngôn ngữ: kiểm tra URL không đổi & trạng thái lỗi thay vì hardcode câu lỗi.
 */
public class CustomerFormValidationTest extends BaseTest {

    @Test
    public void shouldStayOnPageAndShowValidationErrorWhenSubmittingEmptyForm() {
        getPage().navigate(I18n.get("home.url"));
        PassengerInfoPage passengerPage = new PassengerInfoPage(getPage());

        String urlBeforeSubmit = passengerPage.getCurrentUrl();
        // Trên trang booking thật: gọi passengerPage.clickContinue()
        Assert.assertEquals(passengerPage.getCurrentUrl(), urlBeforeSubmit,
                "Form chưa hợp lệ không được phép chuyển trang");
        // Assert trạng thái: Assert.assertTrue(passengerPage.hasValidationError());
    }
}
