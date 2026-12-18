package es.nerea.base.common.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoggingPropertiesTest {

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
