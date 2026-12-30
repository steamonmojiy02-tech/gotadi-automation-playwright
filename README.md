# Gotadi Automation Playwright Demo (Java 21 + TestNG + Allure)

Demo chuẩn hóa theo kiến trúc:
- **Model & Test Data (`record` mặc định):** `FlightSearchData`, `HotelSearchData`, `CustomerData` bất biến, tính ngày động theo `Asia/Ho_Chi_Minh` và đồng nhất naming `departureDate()`, `returnDate()`, `checkInDate()`, `checkOutDate()` (gắn `@JsonIgnore`), `JsonDataReader` bật `FAIL_ON_UNKNOWN_PROPERTIES = false`.
- **Page Objects & Locators:** Giữ locator trực tiếp trong `FlightResultPage`, `HotelPage`, `PassengerInfoPage`. Card chuyến bay luôn scoped vào `div[role="button"].md\:flex` để tránh nhân đôi mobile/desktop.
- **Concurrency & Listeners:** `BaseTest` là nguồn sự thật duy nhất cho `ThreadLocal` (`tlPlaywright`, `tlBrowser`, `tlContext`, `tlPage`). `AllureListener` chỉ đọc qua `BaseTest.getPage()` / `BaseTest.getContext()` và dọn artifact theo thứ tự: Screenshot → lấy `videoPath` → `Tracing.stop()` → đóng page/context → `attachVideo()`.
- **Retry Policy:** `RetryAnalyzer` + `RetryListener` (`IAnnotationTransformer`), `MAX_RETRY_COUNT = 1`, chỉ retry `TimeoutError`, không retry `AssertionError`.
- **Auth & i18n:** `AuthSessionManager` lưu `target/auth/gotadi-auth-<lang>.json` (đã loại trừ trong `.gitignore`), hỗ trợ `-Dlang=vi|en`.
- **CI/CD:** `.github/workflows/gotadi-autotest.yml` tách 3 job: `auth-setup` → `playwright-tests` → `notify`.

## Cách chạy nhanh

### 1. Cài trình duyệt Playwright (chỉ cần chạy 1 lần)
```bash
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"
```

### 2. Chạy unit test kiểm chứng record, ngày động, i18n, retry (không cần mạng)
```bash
mvn test -Dtest=RecordAndDataDemoTest
```

### 3. Chạy suite đầy đủ theo ngôn ngữ
```bash
mvn test -Dlang=vi -Dheadless=false
mvn test -Dlang=en -Dheadless=true
```

### 4. Tạo session đăng nhập trước khi chạy test có auth
```bash
export GOTADI_TEST_USER="your-account@example.com"
export GOTADI_TEST_PASS="your-password"
mvn test -DsuiteXmlFile=testng-auth.xml -Dlang=vi
```

### 5. Xem báo cáo Allure
```bash
mvn allure:serve
```

## Các điểm đã tối ưu
- `BaseTest` tái sử dụng `Playwright` & `Browser` theo từng worker thread và đóng sạch trong `@AfterSuite`.
- `LogMasker` che email, số điện thoại, họ tên trong log/Allure.
- `pom.xml` ép `-Dfile.encoding=UTF-8` để log tiếng Việt không lỗi font trên Windows/CI.
