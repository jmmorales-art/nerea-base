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
        String title = messages.getMessage(titleKey, null, null, locale);
        String detail = messages.getMessage(code.messageKey(), null, null, locale);
        // Switch both fields together so Content-Language describes the entire response.
        if (title == null || detail == null) {
            locale = languages.defaultLocale();
            title = messages.getMessage(titleKey, null, messages.getMessage("common.error", null, "Error", locale), locale);
            detail = messages.getMessage(code.messageKey(), null,
                    messages.getMessage("common.fallback", null, "Error", locale), locale);
        }

        headers.setContentLanguage(locale);
        var vary = new ArrayList<>(headers.getVary());
        if (!vary.contains("*") && vary.stream().noneMatch(HttpHeaders.ACCEPT_LANGUAGE::equalsIgnoreCase)) {
            vary.add(HttpHeaders.ACCEPT_LANGUAGE);
            headers.setVary(vary);
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("about:blank"));
        problem.setTitle(title);
        problem.setProperty("code", code.value());
        return problem;
    }
}
