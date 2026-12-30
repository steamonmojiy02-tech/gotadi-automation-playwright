package com.gotadi.pages;

import com.gotadi.utils.I18n;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

import java.util.List;

/**
 * Trang kết quả tìm kiếm chuyến bay Gotadi.
 * Lưu ý DOM: mỗi card gtd-flight-result-item chứa cả bản mobile và desktop;
 * luôn scoped vào block Desktop (div[role="button"].md\:flex) để tránh nhân đôi dữ liệu.
 */
public class FlightResultPage extends BasePage {
    // Locator giữ trực tiếp trong Page class (compile-time safe)
    private final Locator flightCards;
    private final Locator filterPanel;
    private final Locator sortTabs;
    private final Locator desktopCardBlock;

    public FlightResultPage(Page page) {
        super(page);
        this.flightCards = page.locator("gtd-flight-result-item");
        this.filterPanel = page.locator("gtd-flight-filter-panel");
        this.sortTabs = page.locator("gtd-flight-sort-tabs");
        this.desktopCardBlock = flightCards.locator("div[role=\"button\"].md\\:flex");
    }

    @Step("Chờ danh sách chuyến bay tải xong")
    public FlightResultPage waitForResultsLoaded() {
        log.info("Chờ kết quả chuyến bay hiển thị");
        waitForVisible(desktopCardBlock);
        return this;
    }

    @Step("Lọc chuyến bay theo hãng: {airlineName}")
    public FlightResultPage filterByAirline(String airlineName) {
        log.info("Chọn bộ lọc hãng bay: {}", airlineName);
        filterPanel.locator("button").filter(new Locator.FilterOptions().setHasText(airlineName)).first().click();
        waitForResultsLoaded();
        return this;
    }

    @Step("Đặt lại toàn bộ bộ lọc chuyến bay")
    public FlightResultPage resetFilters() {
        String resetLabel = I18n.get("filter.reset");
        log.info("Nhấn nút đặt lại bộ lọc: {}", resetLabel);
        filterPanel.locator("button").filter(new Locator.FilterOptions().setHasText(resetLabel)).first().click();
        waitForResultsLoaded();
        return this;
    }

    @Step("Chọn tab sắp xếp: {tabLabel}")
    public FlightResultPage selectSortTab(String tabLabel) {
        log.info("Chọn tab sắp xếp: {}", tabLabel);
        sortTabs.locator("button").filter(new Locator.FilterOptions().setHasText(tabLabel)).first().click();
        waitForResultsLoaded();
        return this;
    }

    @Step("Chọn sắp xếp khác: {optionText}")
    public FlightResultPage selectOtherSort(String optionText) {
        String otherSortLabel = I18n.get("sort.other");
        log.info("Mở '{}' và chọn '{}'", otherSortLabel, optionText);
        sortTabs.locator("button").filter(new Locator.FilterOptions().setHasText(otherSortLabel)).first().click();
        page.getByText(optionText, new Page.GetByTextOptions().setExact(false)).first().click();
        waitForResultsLoaded();
        return this;
    }

    public List<String> getDisplayedAirlines() {
        return desktopCardBlock.locator("img[alt]").all().stream()
                .map(img -> img.getAttribute("alt"))
                .filter(alt -> alt != null && !alt.isBlank())
                .map(String::trim)
                .toList();
    }

    public List<Long> getDisplayedPrices() {
        return desktopCardBlock.locator("p:has-text(\"VND\")").allInnerTexts().stream()
                .map(text -> text.replaceAll("[^0-9]", ""))
                .filter(digits -> !digits.isEmpty())
                .map(Long::parseLong)
                .toList();
    }

    public PassengerInfoPage selectFirstFlight() {
        log.info("Chọn chuyến bay đầu tiên ở khối Desktop");
        desktopCardBlock.first().click();
        return new PassengerInfoPage(page);
    }
}
