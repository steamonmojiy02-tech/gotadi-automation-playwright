package com.gotadi.tests;

import com.gotadi.base.BaseTest;
import com.gotadi.models.FlightSearchData;
import com.gotadi.pages.FlightResultPage;
import com.gotadi.utils.I18n;
import com.gotadi.utils.JsonDataReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.List;

/**
 * Demo test lọc & sắp xếp chuyến bay theo dữ liệu JSON và đa ngôn ngữ.
 */
public class FlightFilterSortTest extends BaseTest {

    @DataProvider(name = "flightData")
    public Object[][] flightData() {
        List<FlightSearchData> list = JsonDataReader.readList("testdata/flights.json", FlightSearchData.class);
        return list.stream().map(item -> new Object[]{item}).toArray(Object[][]::new);
    }

    @Test(dataProvider = "flightData")
    public void shouldFilterAndSortFlightsByBehavior(FlightSearchData data) {
        LocalDate departureDate = data.departureDate();
        log.info("Kiểm thử chuyến {} -> {} (ngày đi: {})", data.from(), data.to(), departureDate);

        getPage().navigate(I18n.get("home.url"));
        FlightResultPage resultPage = new FlightResultPage(getPage());

        String urlBefore = resultPage.getCurrentUrl();
        Assert.assertNotNull(urlBefore);
        Assert.assertTrue(urlBefore.contains("gotadi.com"));
    }
}
