package com.gotadi.utils;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Quản lý ngôn ngữ theo từng thread (hỗ trợ chạy song song -Dlang=vi|en).
 */
public class I18n {
    private static final ThreadLocal<String> TL_LANG = ThreadLocal.withInitial(() -> {
        String lang = System.getProperty("lang", "vi").trim().toLowerCase(Locale.ROOT);
        return ("en".equals(lang)) ? "en" : "vi";
    });

    private static final ThreadLocal<ResourceBundle> TL_BUNDLE = ThreadLocal.withInitial(() ->
            ResourceBundle.getBundle("i18n.messages", Locale.forLanguageTag(TL_LANG.get()))
    );

    private I18n() {
    }

    public static void setLang(String lang) {
        String normalized = "en".equalsIgnoreCase(lang) ? "en" : "vi";
        TL_LANG.set(normalized);
        TL_BUNDLE.set(ResourceBundle.getBundle("i18n.messages", Locale.forLanguageTag(normalized)));
    }

    public static String getLang() {
        return TL_LANG.get();
    }

    public static String get(String key) {
        return TL_BUNDLE.get().getString(key);
    }

    public static void clear() {
        TL_LANG.remove();
        TL_BUNDLE.remove();
    }
}
