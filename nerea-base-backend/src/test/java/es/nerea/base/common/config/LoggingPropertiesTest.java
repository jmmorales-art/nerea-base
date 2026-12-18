package es.nerea.base.common.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoggingPropertiesTest {

    @Test
    void disablesDirectOutputAndSensitiveDiagnostics() throws IOException {
        var source = new YamlPropertySourceLoader()
                .load("defaults", new ClassPathResource("application.yaml")).getFirst();
        for (String key : new String[] {"spring.jpa.show-sql", "spring.http.log-request-details",
                "spring.mvc.log-request-details", "spring.mvc.log-resolved-exception",
                "server.tomcat.accesslog.enabled"}) {
            assertEquals(false, source.getProperty(key), key);
        }
        for (String category : new String[] {"org.hibernate.SQL", "org.hibernate.orm.jdbc.bind",
                "org.hibernate.orm.jdbc.extract", "org.springframework.jdbc", "org.postgresql",
                "com.zaxxer.hikari", "org.flywaydb"}) {
            assertEquals("OFF", source.getProperty("logging.level." + category), category);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "application.yaml, MASKED, SANITIZED",
            "application-local.yaml, FULL, FULL",
            "application-test.yaml, FULL, FULL",
            "application-prod.yaml, MASKED, SANITIZED"
    })
    void bindsLoggingPolicyWithoutStartingApplication(String file,
            LoggingProperties.ContextPolicy context, LoggingProperties.StacktracePolicy stack) throws IOException {
        var loader = new YamlPropertySourceLoader();
        var environment = new StandardEnvironment();
        var source = loader.load(file, new ClassPathResource(file)).getFirst();
        environment.getPropertySources().addFirst(source);
        var settings = Binder.get(environment).bind("nerea.logging", LoggingProperties.class).get();
        assertEquals(context, settings.contextPolicy());
        assertEquals(stack, settings.stacktracePolicy());
    }
}
