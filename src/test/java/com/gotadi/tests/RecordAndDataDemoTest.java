package com.gotadi.tests;

import com.gotadi.auth.AuthSessionManager;
import com.gotadi.listeners.RetryAnalyzer;
import com.gotadi.models.CustomerData;
import com.gotadi.models.FlightSearchData;
import com.gotadi.models.HotelSearchData;
import com.gotadi.utils.I18n;
import com.gotadi.utils.JsonDataReader;
import com.gotadi.utils.LogMasker;
import com.microsoft.playwright.TimeoutError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Test chạy nhanh offline (không mở trình duyệt) để kiểm chứng record, ngày động,
 * @JsonIgnore, đa ngôn ngữ I18n, LogMasker, AuthSessionManager và RetryAnalyzer.
 */
public class RecordAndDataDemoTest {
    private static final Logger log = LoggerFactory.getLogger(RecordAndDataDemoTest.class);
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @Test
    public void verifyFlightRecordAndDynamicDates() {
        List<FlightSearchData> flights = JsonDataReader.readList("testdata/flights.json", FlightSearchData.class);
        Assert.assertFalse(flights.isEmpty(), "Danh sách flights.json không được rỗng");

        FlightSearchData oneWay = flights.getFirst();
        log.info("Chuyến bay demo: {} -> {}, oneWay={}, ngày đi={}",
                oneWay.from(), oneWay.to(), oneWay.oneWay(), oneWay.departureDate());

        Assert.assertEquals(oneWay.departureDate(), LocalDate.now(VN_ZONE).plusDays(oneWay.departureOffsetDays()));
        Assert.assertNull(oneWay.returnDate(), "Chuyến một chiều không có ngày về");

        FlightSearchData roundTrip = flights.get(1);
        Assert.assertEquals(roundTrip.returnDate(), LocalDate.now(VN_ZONE).plusDays(roundTrip.returnOffsetDays()));
    }

    @Test
    public void verifyHotelAndCustomerRecordsAndMasking() {
        List<HotelSearchData> hotels = JsonDataReader.readList("testdata/hotels.json", HotelSearchData.class);
        List<CustomerData> customers = JsonDataReader.readList("testdata/customers.json", CustomerData.class);

        HotelSearchData hotel = hotels.getFirst();
        CustomerData customer = customers.getFirst();

        Assert.assertTrue(hotel.checkOutDate().isAfter(hotel.checkInDate()));
        Assert.assertFalse(customer.email().isBlank());

        String maskedEmail = LogMasker.maskEmail(customer.email());
        String maskedPhone = LogMasker.maskPhone(customer.phone());
        Assert.assertTrue(maskedEmail.contains("***"));
        Assert.assertTrue(maskedPhone.startsWith("*"));
        Assert.assertFalse(maskedEmail.contains("demo.qa"));
    }

    @Test
    public void verifyI18nSwitching() {
        I18n.setLang("en");
        Assert.assertEquals(I18n.get("filter.reset"), "Reset");
        I18n.setLang("vi");
        Assert.assertEquals(I18n.get("filter.reset"), "Đặt lại");
        I18n.clear();
    }

    @Test
    public void verifyRetryPolicyOnlyRetriesTimeoutError() {
        Assert.assertTrue(RetryAnalyzer.shouldRetry(new TimeoutError("Timeout 30000ms")));
        Assert.assertFalse(RetryAnalyzer.shouldRetry(new AssertionError("Sai giá trị")));
        Assert.assertFalse(RetryAnalyzer.shouldRetry(new IllegalStateException("Lỗi logic")));
    }

    @Test
    public void verifyAuthSessionPathConvention() {
        AuthSessionManager manager = new AuthSessionManager();
        Assert.assertTrue(manager.getSessionPath("vi").toString().endsWith("gotadi-auth-vi.json"));
        Assert.assertTrue(manager.getSessionPath("en").toString().endsWith("gotadi-auth-en.json"));
    }
}
