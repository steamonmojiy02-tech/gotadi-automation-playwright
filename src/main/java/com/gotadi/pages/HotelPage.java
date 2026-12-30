package com.gotadi.pages;

import com.gotadi.models.HotelSearchData;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

/**
 * Trang tìm kiếm khách sạn Gotadi.
 */
public class HotelPage extends BasePage {
    private final Locator destinationInput;
    private final Locator placeSuggestions;
    private final Locator datePicker;

    public HotelPage(Page page) {
        super(page);
        this.destinationInput = page.locator("[data-cy=\"search-box-hotel-destination\"] input");
        this.placeSuggestions = page.locator("li.place-item-wrapper");
        this.datePicker = page.locator("gtd-search-box-hotel gtd-choose-time");
    }

    @Step("Nhập điểm đến khách sạn: {data.destination}")
    public HotelPage enterDestination(HotelSearchData data) {
        log.info("Nhập điểm đến khách sạn: {} ({} -> {})",
                data.destination(), data.checkInDate(), data.checkOutDate());
        destinationInput.click();
        destinationInput.fill(data.destination());
        placeSuggestions.first().waitFor();
        placeSuggestions.first().click();
        return this;
    }

    @Step("Mở bộ chọn ngày nhận/trả phòng")
    public HotelPage openDatePicker() {
        log.info("Mở lịch chọn ngày khách sạn");
        datePicker.first().click();
        return this;
    }
}
