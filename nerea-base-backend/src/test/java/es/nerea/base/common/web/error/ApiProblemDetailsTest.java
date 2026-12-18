package es.nerea.base.common.web.error;

import es.nerea.base.common.config.I18nProperties;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class ApiProblemDetailsTest {

    private final Locale spanish = Locale.forLanguageTag("es");
    private final I18nProperties languages = new I18nProperties(Locale.ENGLISH, List.of(spanish, Locale.ENGLISH));

    @Test
    void rejectsUnsupportedDefaultAndEmptyList() {
        assertThrows(IllegalArgumentException.class, () -> new I18nProperties(Locale.FRENCH, List.of(spanish)));
        assertThrows(IllegalArgumentException.class, () -> new I18nProperties(spanish, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new I18nProperties(Locale.ROOT, List.of(Locale.ROOT)));
    }

    @Test
    void missingOrBlankDetailUsesGenericMessageInRequestedLanguage() {
        var messages = new StaticMessageSource();
        messages.addMessage("common.title.404", spanish, "No encontrado");
        messages.addMessage("common.RESOURCE_NOT_FOUND", spanish, " ");
        messages.addMessage("common.fallback", spanish, "Solicitud fallida");
        var headers = new HttpHeaders();
        var result = new ApiProblemDetails(messages, languages).create(
                HttpStatus.NOT_FOUND, CommonErrorCode.RESOURCE_NOT_FOUND, spanish, headers);
        assertEquals("No encontrado", result.getTitle());
        assertEquals("Solicitud fallida", result.getDetail());
        assertEquals(spanish, headers.getContentLanguage());
    }

    @Test
    void missingTranslationSwitchesBothFieldsAndKeepsExistingHeaders() {
        var messages = new StaticMessageSource();
        messages.addMessage("common.title.404", spanish, "No encontrado");
        messages.addMessage("common.title.404", Locale.ENGLISH, "Not Found");
        messages.addMessage("common.RESOURCE_NOT_FOUND", Locale.ENGLISH, "Missing resource");
        var headers = new HttpHeaders();
        headers.setVary(List.of("Origin"));
        var result = new ApiProblemDetails(messages, languages).create(
                HttpStatus.NOT_FOUND, CommonErrorCode.RESOURCE_NOT_FOUND, spanish, headers);
        assertEquals("Not Found", result.getTitle());
        assertEquals("Missing resource", result.getDetail());
        assertEquals(Locale.ENGLISH, headers.getContentLanguage());
        assertTrue(headers.getVary().containsAll(List.of("Origin", "Accept-Language")));
    }

    @Test
    void missingKeysUseSafeFallbackAndPreserveCode() {
        var messages = new StaticMessageSource();
        var factory = new ApiProblemDetails(messages, languages);
        var code = CommonErrorCode.INTERNAL_ERROR;
        var headers = new HttpHeaders();
        var emergency = factory.create(HttpStatus.INTERNAL_SERVER_ERROR, code, spanish, headers);
        assertEquals("Error", emergency.getDetail());
        assertEquals(500, emergency.getStatus());
        assertEquals("INTERNAL_ERROR", emergency.getProperties().get("code"));
        messages.addMessage("common.fallback", Locale.ENGLISH, "Unable to complete request");
        assertEquals("Unable to complete request", factory.create(
                HttpStatus.INTERNAL_SERVER_ERROR, code, spanish, headers).getDetail());
    }
}
