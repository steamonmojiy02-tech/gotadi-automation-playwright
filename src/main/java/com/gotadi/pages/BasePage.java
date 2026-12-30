package com.gotadi.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lớp cha chứa thao tác Playwright dùng chung cho toàn bộ Page Object.
 */
public abstract class BasePage {
    protected final Page page;
    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected BasePage(Page page) {
        this.page = page;
    }

    public String getCurrentUrl() {
        return page.url();
    }

    protected void navigateTo(String url) {
        log.info("Mở trang: {}", url);
        page.navigate(url);
    }

    protected void waitForVisible(Locator locator) {
        locator.first().waitFor();
    }
}
