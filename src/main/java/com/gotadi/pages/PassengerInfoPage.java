package com.gotadi.pages;

import com.gotadi.models.CustomerData;
import com.gotadi.utils.LogMasker;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

/**
 * Trang thông tin hành khách / liên hệ khi đặt chỗ.
 * Lưu ý: kiểm tra lại selector input[name=...] thực tế trên trang booking khi chạy E2E live.
 */
public class PassengerInfoPage extends BasePage {
    private final Locator fullNameInput;
    private final Locator emailInput;
    private final Locator phoneInput;
    private final Locator continueButton;
    private final Locator validationErrors;

    public PassengerInfoPage(Page page) {
        super(page);
        this.fullNameInput = page.locator("input[name='fullName']");
        this.emailInput = page.locator("input[name='email']");
        this.phoneInput = page.locator("input[name='phone']");
        this.continueButton = page.locator("button[type='submit']");
        this.validationErrors = page.locator(".p-error, [aria-invalid='true'], .ng-invalid.ng-touched");
    }

    @Step("Điền thông tin liên hệ khách hàng")
    public PassengerInfoPage fillCustomerInfo(CustomerData customer) {
        log.info("Điền thông tin liên hệ: name={}, email={}, phone={}",
                LogMasker.maskName(customer.fullName()),
                LogMasker.maskEmail(customer.email()),
                LogMasker.maskPhone(customer.phone()));
        fullNameInput.fill(customer.fullName());
        emailInput.fill(customer.email());
        phoneInput.fill(customer.phone());
        return this;
    }

    @Step("Nhấn nút tiếp tục")
    public PassengerInfoPage clickContinue() {
        log.info("Nhấn nút tiếp tục trên trang thông tin hành khách");
        continueButton.first().click();
        return this;
    }

    public boolean hasValidationError() {
        return validationErrors.count() > 0 && validationErrors.first().isVisible();
    }

    public String getEmailValue() {
        return emailInput.inputValue();
    }
}
