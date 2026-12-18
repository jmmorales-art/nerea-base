package es.nerea.base.common.web.error;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import es.nerea.base.common.config.LoggingProperties;
import es.nerea.base.common.config.LoggingProperties.ContextPolicy;
import es.nerea.base.common.config.LoggingProperties.StacktracePolicy;
import es.nerea.base.common.web.HealthController;
import es.nerea.base.identity.application.exception.UserNotFoundException;
import es.nerea.base.identity.entity.user.UserEntity;
import es.nerea.base.identity.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.servlet.HandlerMapping;

import java.sql.SQLException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@WebMvcTest(HealthController.class)
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class LoggingSecurityTest {

    private static final String CANARY = "synthetic-security-canary";
    private static final Map<String, Object> INPUT = Map.of(
            "password", CANARY, "hash", CANARY, "passwordHash", CANARY,
            "token", CANARY, "credentials", CANARY, "privateKey", CANARY,
            "secret", CANARY, "email", CANARY, "username", CANARY);

    @ParameterizedTest
    @CsvSource({"FULL,FULL", "FULL,SANITIZED", "MASKED,FULL", "MASKED,SANITIZED",
            "OMITTED,FULL", "OMITTED,SANITIZED"})
    void protectsAllPolicies(ContextPolicy context, StacktracePolicy stack, CapturedOutput output) {
        var diagnostics = new SafeExceptionLogger(new LoggingProperties(context, stack));
        diagnostics.functional(new UserNotFoundException(INPUT), HttpStatus.NOT_FOUND,
                INPUT.keySet().toArray(String[]::new));

        var request = new MockHttpServletRequest("POST", "/" + CANARY);
        request.setQueryString("token=" + CANARY);
        request.addHeader("Authorization", "Bearer " + CANARY);
        request.addHeader("Cookie", "session=" + CANARY);
        request.setAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE, "/" + CANARY);
        var cause = new SQLException("jdbc:postgresql://localhost/test?password=" + CANARY, "42P01");
        cause.setStackTrace(new StackTraceElement[] {
                new StackTraceElement("example.Driver", "connect", CANARY, 17)
        });
        cause.addSuppressed(new IllegalStateException("private key " + CANARY));
        var error = new IllegalArgumentException("hash " + CANARY, cause);
        diagnostics.technical(error, HttpStatus.INTERNAL_SERVER_ERROR,
                CommonErrorCode.INTERNAL_ERROR, new ServletWebRequest(request));

        String console = output.getAll();
        assertTrue(console.contains("code=USER_NOT_FOUND"));
        assertTrue(console.contains("Caused by: java.sql.SQLException"));
        assertTrue(console.contains("example.Driver.connect:17"));
        assertTrue(console.contains("Suppressed: java.lang.IllegalStateException"));
        assertEquals(stack == StacktracePolicy.FULL, console.contains("SQLSTATE 42P01"));
        assertFalse(console.contains(CANARY));
        assertFalse(console.contains("passwordHash="));
    }

    @Test
    void objectRepresentationsExcludeCredentials() {
        var user = new User();
        var entity = new UserEntity();
        user.setPassword(CANARY);
        entity.setPassword(CANARY);
        assertFalse(user.toString().contains(CANARY));
        assertFalse(entity.toString().contains(CANARY));
        assertFalse(new UserNotFoundException(INPUT).toString().contains(CANARY));
    }

    @Test
    void generalConsoleNeverRendersMessagesOrThrowablesEvenAtTrace(CapturedOutput output) {
        for (String category : new String[] {"org.hibernate.SQL", "org.hibernate.orm.jdbc.bind",
                "org.hibernate.orm.jdbc.extract", "org.springframework.jdbc", "org.postgresql",
                "com.zaxxer.hikari", "org.flywaydb", "org.springframework.web", "es.nerea.base.other"}) {
            Logger logger = (Logger) LoggerFactory.getLogger(category);
            Level previous = logger.getLevel();
            try {
                logger.setLevel(Level.TRACE);
                logger.trace("bind {}", CANARY);
                logger.debug("Authorization: {}", CANARY);
                logger.info("connection {}", CANARY);
                logger.warn("token {}", CANARY);
                logger.error("secret " + CANARY, new SQLException(CANARY));
            } finally {
                logger.setLevel(previous);
            }
        }
        assertTrue(output.getAll().contains("TRACE"));
        assertTrue(output.getAll().contains("ERROR"));
        assertFalse(output.getAll().contains(CANARY));
    }
}
