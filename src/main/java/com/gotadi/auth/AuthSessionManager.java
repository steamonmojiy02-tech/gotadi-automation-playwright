package com.gotadi.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.BrowserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;

/**
 * Lưu và kiểm tra phiên đăng nhập Gotadi (cookies + localStorage) theo ngôn ngữ:
 * target/auth/gotadi-auth-<lang>.json
 */
public class AuthSessionManager {
    private static final Logger log = LoggerFactory.getLogger(AuthSessionManager.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Path AUTH_DIR = Paths.get("target", "auth");
    private static final Duration MAX_SESSION_AGE = Duration.ofHours(12);

    public Path getSessionPath(String lang) {
        String normalized = "en".equalsIgnoreCase(lang) ? "en" : "vi";
        return AUTH_DIR.resolve("gotadi-auth-" + normalized + ".json");
    }

    public void saveSession(BrowserContext context, String lang) {
        Path path = getSessionPath(lang);
        try {
            Files.createDirectories(path.getParent());
            context.storageState(new BrowserContext.StorageStateOptions().setPath(path));
            log.info("Đã lưu phiên đăng nhập [{}] tại {}", lang, path);
        } catch (IOException e) {
            throw new RuntimeException("Không thể lưu storageState tại: " + path, e);
        }
    }

    public boolean hasValidSession(String lang) {
        Path path = getSessionPath(lang);
        if (!Files.exists(path)) {
            log.info("Chưa có file session [{}] tại {}", lang, path);
            return false;
        }
        try {
            Instant lastModified = Files.getLastModifiedTime(path).toInstant();
            if (Duration.between(lastModified, Instant.now()).compareTo(MAX_SESSION_AGE) > 0) {
                log.warn("File session [{}] đã quá hạn {} giờ", lang, MAX_SESSION_AGE.toHours());
                return false;
            }
            JsonNode root = MAPPER.readTree(path.toFile());
            boolean hasCookies = root.has("cookies") && root.get("cookies").isArray() && !root.get("cookies").isEmpty();
            boolean hasOrigins = root.has("origins") && root.get("origins").isArray() && !root.get("origins").isEmpty();
            return hasCookies || hasOrigins;
        } catch (IOException e) {
            log.warn("Không đọc được file session [{}]: {}", lang, e.getMessage());
            return false;
        }
    }
}
