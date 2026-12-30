package com.gotadi.tests;

import com.gotadi.base.BaseTest;
import com.gotadi.models.HotelSearchData;
import com.gotadi.pages.HotelPage;
import com.gotadi.utils.I18n;
import com.gotadi.utils.JsonDataReader;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;

/**
 * Demo test tìm kiếm khách sạn bằng record HotelSearchData.
 */
public class HotelSearchTest extends BaseTest {

    @Test
    public void shouldLoadHotelPageWithDynamicDates() {
        HotelSearchData hotelData = JsonDataReader.readList("testdata/hotels.json", HotelSearchData.class).getFirst();
        LocalDate checkIn = hotelData.checkInDate();
        LocalDate checkOut = hotelData.checkOutDate();
        log.info("Tìm khách sạn tại {} từ {} đến {}", hotelData.destination(), checkIn, checkOut);

        getPage().navigate(I18n.get("home.url"));
        HotelPage hotelPage = new HotelPage(getPage());
        Assert.assertTrue(hotelPage.getCurrentUrl().contains("gotadi.com"));
    }
}
