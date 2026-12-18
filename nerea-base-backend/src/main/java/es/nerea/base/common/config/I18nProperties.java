package es.nerea.base.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Locale;

@ConfigurationProperties("nerea.i18n")
public record I18nProperties(Locale defaultLocale, List<Locale> supportedLocales) {

    public I18nProperties {
        if (defaultLocale == null || supportedLocales == null || !supportedLocales.contains(defaultLocale)
                || supportedLocales.stream().anyMatch(locale -> locale == null
                        || !locale.getLanguage().matches("[a-z]{2,3}"))) {
            throw new IllegalArgumentException("Configure valid supported locales including nerea.i18n.default-locale");
        }
        supportedLocales = List.copyOf(supportedLocales);
    }
}
