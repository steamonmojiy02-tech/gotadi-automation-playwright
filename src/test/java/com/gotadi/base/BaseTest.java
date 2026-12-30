package com.gotadi.base;

import com.gotadi.auth.AuthSessionManager;
import com.gotadi.utils.I18n;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Một nguồn sự thật duy nhất cho vòng đời Playwright ThreadLocal.
 * Tái sử dụng Playwright & Browser theo từng worker thread trong suốt suite
 * (chỉ tạo mới BrowserContext/Page ở mỗi @BeforeMethod) để giảm thời gian khởi chạy.
 */
public abstract class BaseTest {
    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final AuthSessionManager authSessionManager = new AuthSessionManager();

    private static final ThreadLocal<Playwright> tlPlaywright = new ThreadLocal<>();
    private static final ThreadLocal<Browser> tlBrowser = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> tlContext = new ThreadLocal<>();
    private static final ThreadLocal<Page> tlPage = new ThreadLocal<>();

    private static final ConcurrentLinkedQueue<Playwright> ALL_PLAYWRIGHTS = new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<Browser> ALL_BROWSERS = new ConcurrentLinkedQueue<>();

    public static Page getPage() {
        return tlPage.get();
    }

    public static BrowserContext getContext() {
        return tlContext.get();
    }

    protected boolean useSavedAuth() {
        return false;
    }

    private Browser getOrCreateBrowser() {
        Browser browser = tlBrowser.get();
        if (browser != null && browser.isConnected()) {
            return browser;
        }
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        Playwright playwright = tlPlaywright.get();
        if (playwright == null) {
            playwright = Playwright.create();
            tlPlaywright.set(playwright);
            ALL_PLAYWRIGHTS.add(playwright);
        }
        log.info("Khởi tạo Browser dùng chung cho thread (headless={})", headless);
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        tlBrowser.set(browser);
        ALL_BROWSERS.add(browser);
        return browser;
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String lang = I18n.getLang();
        Browser browser = getOrCreateBrowser();

        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
                .setViewportSize(1440, 900)
                .setRecordVideoDir(Paths.get("target", "videos"));

        if (useSavedAuth() && authSessionManager.hasValidSession(lang)) {
            Path sessionPath = authSessionManager.getSessionPath(lang);
            log.info("Nạp storageState từ {}", sessionPath);
            contextOptions.setStorageStatePath(sessionPath);
        }

        BrowserContext context = browser.newContext(contextOptions);
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));

        Page page = context.newPage();

        tlContext.set(context);
        tlPage.set(page);
    }

    /**
     * Đóng page & context an toàn (có guard để tránh đóng lặp sau khi AllureListener đã flush video).
     */
    public static void closePageAndContextSafely() {
        Page page = tlPage.get();
        if (page != null) {
            try {
                if (!page.isClosed()) {
                    page.close();
                }
            } finally {
                tlPage.remove();
            }
        }

        BrowserContext context = tlContext.get();
        if (context != null) {
            try {
                context.close();
            } finally {
                tlContext.remove();
            }
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        closePageAndContextSafely();
        I18n.clear();
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        Browser browser;
        while ((browser = ALL_BROWSERS.poll()) != null) {
            try {
                browser.close();
            } catch (Exception e) {
                log.warn("Lỗi đóng Browser khi kết thúc suite: {}", e.getMessage());
            }
        }
        tlBrowser.remove();

        Playwright playwright;
        while ((playwright = ALL_PLAYWRIGHTS.poll()) != null) {
            try {
                playwright.close();
            } catch (Exception e) {
                log.warn("Lỗi đóng Playwright khi kết thúc suite: {}", e.getMessage());
            }
        }
        tlPlaywright.remove();
    }
}
