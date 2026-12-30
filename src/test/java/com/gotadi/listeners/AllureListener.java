package com.gotadi.listeners;

import com.gotadi.base.BaseTest;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Thu thập artifact khi test fail theo đúng thứ tự:
 * Screenshot -> lấy videoPath -> Tracing.stop() -> đóng page/context -> attachVideo().
 */
public class AllureListener implements ITestListener {
    private static final Logger log = LoggerFactory.getLogger(AllureListener.class);

    @Override
    public void onTestFailure(ITestResult result) {
        Page page = BaseTest.getPage();
        BrowserContext context = BaseTest.getContext();
        String testName = result.getMethod().getMethodName();
        Path videoPath = null;
        Path tracePath = Paths.get("target", "traces", testName + "-" + System.currentTimeMillis() + ".zip");

        if (page == null || context == null) {
            log.info("Test '{}' không dùng Playwright Page, bỏ qua thu thập media artifact", testName);
            return;
        }

        // 1. Screenshot
        try {
            byte[] screenshot = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
            Allure.addAttachment("Screenshot - " + testName, "image/png", new ByteArrayInputStream(screenshot), ".png");
            log.info("Đã chụp screenshot cho test fail '{}'", testName);
        } catch (Exception e) {
            log.warn("Không thể chụp screenshot cho '{}': {}", testName, e.getMessage());
        }

        // 2. Lấy videoPath trước khi đóng page/context
        try {
            if (page.video() != null) {
                videoPath = page.video().path();
            }
        } catch (Exception e) {
            log.warn("Không lấy được videoPath cho '{}': {}", testName, e.getMessage());
        }

        // 3. Tracing.stop()
        try {
            Files.createDirectories(tracePath.getParent());
            context.tracing().stop(new Tracing.StopOptions().setPath(tracePath));
            try (InputStream traceStream = Files.newInputStream(tracePath)) {
                Allure.addAttachment("Trace - " + testName, "application/zip", traceStream, ".zip");
            }
            log.info("Đã lưu và đính kèm trace tại {}", tracePath);
        } catch (Exception e) {
            log.warn("Không thể dừng/đính kèm trace cho '{}': {}", testName, e.getMessage());
        }

        // 4. Đóng page/context để flush đủ dữ liệu video xuống đĩa
        BaseTest.closePageAndContextSafely();

        // 5. attachVideo()
        attachVideo(testName, videoPath);
    }

    private void attachVideo(String testName, Path videoPath) {
        if (videoPath == null || !Files.exists(videoPath)) {
            log.warn("Không tìm thấy video để đính kèm cho test '{}'", testName);
            return;
        }
        try (InputStream videoStream = Files.newInputStream(videoPath)) {
            Allure.addAttachment("Video - " + testName, "video/webm", videoStream, ".webm");
            log.info("Đã đính kèm video cho test '{}' từ {}", testName, videoPath);
        } catch (IOException e) {
            log.warn("Lỗi đính kèm video cho '{}': {}", testName, e.getMessage());
        }
    }
}
