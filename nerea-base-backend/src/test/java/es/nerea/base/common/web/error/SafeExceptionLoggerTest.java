package es.nerea.base.common.web.error;

import es.nerea.base.common.config.LoggingProperties;
import es.nerea.base.identity.application.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpStatus;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.sql.SQLException;
import java.util.Map;

import static es.nerea.base.common.config.LoggingProperties.ContextPolicy;
import static es.nerea.base.common.config.LoggingProperties.StacktracePolicy;
import static org.junit.jupiter.api.Assertions.*;

class SafeExceptionLoggerTest {

    private final Map<String, Object> input = Map.of(
            "username", " Sample ñ+\n ",
            "password", "hidden",
            "accessToken", "hidden",
            "credentials", "hidden",
            "secret", "hidden",
            "other", "hidden",
            "email", Map.of("secret", "hidden"));

    @ParameterizedTest
    @EnumSource(ContextPolicy.class)
    void onlyApprovedScalarFieldsCanBeLogged(ContextPolicy policy) {
        var logger = new SafeExceptionLogger(new LoggingProperties(policy, StacktracePolicy.FULL));
        String text = logger.context(input, "username", "email", "password", "accessToken", "credentials", "secret");
        assertFalse(text.contains("hidden"));
        assertEquals(switch (policy) {
            case FULL -> "username=\"text,blank=false,outerWhitespace=true\"";
            case MASKED -> "username=\"***\"";
            case OMITTED -> "";
        }, text);
    }

    @Test
    void acceptsOnlyExplicitModuleFields() {
        var logger = new SafeExceptionLogger(new LoggingProperties(ContextPolicy.FULL, StacktracePolicy.FULL));
        var values = Map.<String, Object>of("batchId", "sample", "apiKey", "hidden", "unknown", "hidden");
        assertEquals("", logger.context(values));
        assertEquals("batchId=\"text,blank=false,outerWhitespace=false\"", logger.context(values, "batchId", "apiKey"));
    }

    @ParameterizedTest
    @EnumSource(StacktracePolicy.class)
    void handlesSqlStatesWithoutDriverMessages(StacktracePolicy policy) {
        var logger = new SafeExceptionLogger(new LoggingProperties(ContextPolicy.OMITTED, policy));
        for (String state : new String[] {"42P01", "ZZ991", "08006"}) {
            String trace = logger.trace(new SQLException("private-marker", state));
            assertEquals(policy == StacktracePolicy.FULL, trace.contains("SQLSTATE " + state));
            assertFalse(trace.contains("private-marker"));
        }
        for (String state : new String[] {null, "", "42p01", "42P0", "42P01\n", "42P01 extra"}) {
            assertFalse(logger.trace(new SQLException("private-marker", state)).contains("SQLSTATE"));
        }
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    void functionalErrorHasNoTrace(CapturedOutput output) {
        var logger = new SafeExceptionLogger(new LoggingProperties(ContextPolicy.MASKED, StacktracePolicy.FULL));
        logger.functional(new UserNotFoundException(input), HttpStatus.NOT_FOUND);
        assertFalse(output.getAll().contains("hidden"));
        assertFalse(output.getAll().contains("UserNotFoundException"));
    }

    @ParameterizedTest
    @EnumSource(StacktracePolicy.class)
    void onlyFullIncludesReviewedDiagnostics(StacktracePolicy policy) {
        var logger = new SafeExceptionLogger(new LoggingProperties(ContextPolicy.OMITTED, policy));
        var error = new SQLException("token=hidden", "23505", new ConnectException("Connection refused"));
        error.addSuppressed(new SocketTimeoutException("Read timed out"));
        error.addSuppressed(new ConnectException("Connection refused password=hidden"));
        error.addSuppressed(new SQLException("private", "hidden"));
        error.addSuppressed(new SQLException("private"));
        String trace = logger.trace(error);
        boolean full = policy == StacktracePolicy.FULL;
        assertEquals(full, trace.contains("SQLSTATE 23505"));
        assertEquals(full, trace.contains("Connection refused"));
        assertEquals(full, trace.contains("Read timed out"));
        assertTrue(trace.contains("Caused by: java.net.ConnectException"));
        assertTrue(trace.contains("Suppressed: java.net.SocketTimeoutException"));
        assertFalse(trace.contains("hidden"));
        assertFalse(trace.contains("private"));
    }

    @ParameterizedTest
    @EnumSource(StacktracePolicy.class)
    void preservesFramesAndNestedErrorsWithoutSecrets(StacktracePolicy policy) {
        var logger = new SafeExceptionLogger(new LoggingProperties(ContextPolicy.FULL, policy));
        var root = new IllegalArgumentException("password=hidden");
        var error = new IllegalStateException("token=hidden", root);
        error.addSuppressed(new UnsupportedOperationException("secret=hidden"));
        root.initCause(error);
        String trace = logger.trace(error);
        assertTrue(trace.contains("Suppressed: java.lang.UnsupportedOperationException"));
        assertTrue(trace.contains("Caused by: java.lang.IllegalArgumentException"));
        assertTrue(trace.contains("[already visited]"));
        assertFalse(trace.contains("hidden"));
        for (StackTraceElement frame : root.getStackTrace()) {
            assertTrue(trace.contains(frame.getClassName() + "." + frame.getMethodName() + ":" + frame.getLineNumber()));
        }
    }
}
