package es.nerea.base.common.web.error;

import es.nerea.base.common.application.exception.ErrorCode;
import es.nerea.base.common.config.I18nProperties;
import es.nerea.base.identity.application.exception.IdentityErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@WebMvcTest
@ActiveProfiles("test")
class MessageCatalogTest {

    @Test
    void allPublicCodesAreUniqueAndStable() {
        var seen = new HashSet<String>();
        Stream.concat(Arrays.stream(CommonErrorCode.values()), Arrays.stream(IdentityErrorCode.values()))
                .map(ErrorCode.class::cast)
                .forEach(code -> assertTrue(seen.add(code.value()), code.value()));
        assertEquals(Set.of("INVALID_REQUEST", "MALFORMED_REQUEST", "MISSING_PARAMETER",
                "INVALID_PARAMETER", "VALIDATION_ERROR", "RESOURCE_NOT_FOUND", "METHOD_NOT_ALLOWED",
                "NOT_ACCEPTABLE", "PAYLOAD_TOO_LARGE", "UNSUPPORTED_MEDIA_TYPE", "INTERNAL_ERROR",
                "HTTP_ERROR", "UNAUTHORIZED", "FORBIDDEN", "REQUEST_TIMEOUT", "CONFLICT", "GONE",
                "PRECONDITION_FAILED", "UNPROCESSABLE_CONTENT", "TOO_MANY_REQUESTS", "USER_NOT_FOUND"), seen);
    }

    @Test
    void everySupportedCatalogIsComplete(@Autowired I18nProperties languages) throws IOException {
        for (Locale locale : languages.supportedLocales()) {
            Properties common = catalog("common", locale, CommonErrorCode.values());
            catalog("identity", locale, IdentityErrorCode.values());
            for (int status : List.of(400, 401, 403, 404, 405, 406, 408, 409, 410, 412, 413, 415,
                    422, 429, 500, 502, 503, 504)) {
                assertFalse(common.getProperty("common.title." + status, "").isBlank());
            }
            assertFalse(common.getProperty("common.fallback", "").isBlank());
            assertFalse(common.getProperty("common.error", "").isBlank());
        }
    }

    private Properties catalog(String module, Locale locale, ErrorCode[] codes) throws IOException {
        String path = "i18n/" + module + "/messages_" + locale + ".properties";
        var entries = new Properties();
        try (var reader = new InputStreamReader(new ClassPathResource(path).getInputStream(), StandardCharsets.UTF_8)) {
            entries.load(reader);
        }
        for (ErrorCode code : codes) {
            assertFalse(entries.getProperty(code.messageKey(), "").isBlank(), path + " " + code.messageKey());
        }
        return entries;
    }
}
