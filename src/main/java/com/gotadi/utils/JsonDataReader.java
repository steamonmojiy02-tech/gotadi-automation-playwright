package com.gotadi.utils;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Đọc dữ liệu test từ file JSON trên classpath thành List<record>.
 * Bỏ qua field lạ trong JSON để thêm dữ liệu mới không làm gãy các test cũ.
 */
public class JsonDataReader {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private JsonDataReader() {
    }

    public static <T> List<T> readList(String resourcePath, Class<T> elementType) {
        try (InputStream is = JsonDataReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Không tìm thấy file test data: " + resourcePath);
            }
            return MAPPER.readValue(
                    is,
                    MAPPER.getTypeFactory().constructCollectionType(List.class, elementType)
            );
        } catch (IOException e) {
            throw new RuntimeException("Lỗi đọc JSON từ: " + resourcePath, e);
        }
    }
}
