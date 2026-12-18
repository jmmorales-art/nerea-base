package es.nerea.base.common.config;

import es.nerea.base.common.web.error.ApiProblemDetails;
import es.nerea.base.common.web.error.SafeExceptionLogger;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({I18nProperties.class, LoggingProperties.class})
@Import({ApiProblemDetails.class, SafeExceptionLogger.class})
public class WebConfig implements WebMvcConfigurer {

    @Bean
    LocaleResolver localeResolver(I18nProperties properties) {
        var resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(properties.supportedLocales());
        resolver.setDefaultLocale(properties.defaultLocale());
        return resolver;
    }
}
