package es.nerea.base.common.web.error;

import es.nerea.base.common.application.exception.ErrorCode;
import es.nerea.base.common.config.I18nProperties;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

import java.net.URI;
import java.util.ArrayList;
import java.util.Locale;

public final class ApiProblemDetails {

    private final MessageSource messages;
    private final I18nProperties languages;

    public ApiProblemDetails(MessageSource messages, I18nProperties languages) {
        this.messages = messages;
        this.languages = languages;
    }

    public ProblemDetail create(HttpStatusCode status, ErrorCode code, Locale requested, HttpHeaders headers) {
        Locale locale = languages.supportedLocales().contains(requested) ? requested : languages.defaultLocale();
        String titleKey = "common.title." + status.value();
        String title = localized(titleKey, "common.error", locale);
        String detail = localized(code.messageKey(), "common.fallback", locale);
        // Change language only when even the localized generic text is unavailable.
        if (title == null || detail == null) {
            locale = languages.defaultLocale();
            title = localized(titleKey, "common.error", locale);
            detail = localized(code.messageKey(), "common.fallback", locale);
        }

        headers.setContentLanguage(locale);
        var vary = new ArrayList<>(headers.getVary());
        if (!vary.contains("*") && vary.stream().noneMatch(HttpHeaders.ACCEPT_LANGUAGE::equalsIgnoreCase)) {
            vary.add(HttpHeaders.ACCEPT_LANGUAGE);
            headers.setVary(vary);
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail == null ? "Error" : detail);
        problem.setType(URI.create("about:blank"));
        problem.setTitle(title == null ? "Error" : title);
        problem.setProperty("code", code.value());
        return problem;
    }

    private String localized(String key, String fallbackKey, Locale locale) {
        String message = messages.getMessage(key, null, null, locale);
        if (message == null || message.isBlank()) {
            message = messages.getMessage(fallbackKey, null, null, locale);
        }
        return message == null || message.isBlank() ? null : message;
    }
}
