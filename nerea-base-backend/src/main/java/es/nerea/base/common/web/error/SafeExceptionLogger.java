package es.nerea.base.common.web.error;

import es.nerea.base.common.application.exception.BusinessException;
import es.nerea.base.common.application.exception.ErrorCode;
import es.nerea.base.common.config.LoggingProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerMapping;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.regex.Pattern;

public final class SafeExceptionLogger {

    private static final Logger log = LoggerFactory.getLogger(SafeExceptionLogger.class);
    private static final Pattern SENSITIVE = Pattern.compile(
            "pass|pwd|hash|token|secret|credential|key|auth|cookie|session|bearer|jwt|pin",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern SQL_STATE = Pattern.compile("[0-9A-Z]{5}");
    private static final Pattern JAVA_NAME = Pattern.compile("[a-zA-Z0-9_.$<>]+");
    private final LoggingProperties settings;

    public SafeExceptionLogger(LoggingProperties settings) {
        this.settings = settings;
    }

    public void functional(BusinessException error, HttpStatusCode status, String... allowedFields) {
        if (log.isDebugEnabled()) {
            log.debug("HTTP {} code={} {}", status.value(), error.getErrorCode().value(),
                    context(error.getContext(), allowedFields));
        }
    }

    String context(Map<String, Object> values, String... allowedFields) {
        if (settings.contextPolicy() == LoggingProperties.ContextPolicy.OMITTED) {
            return "";
        }
        var result = new StringJoiner(" ");
        for (String key : allowedFields) {
            if (!key.matches("[a-zA-Z][a-zA-Z0-9]*") || SENSITIVE.matcher(key).find()) {
                continue;
            }
            Object value = values.get(key);
            if (!(value instanceof String || value instanceof UUID)) {
                continue;
            }
            String text = settings.contextPolicy() == LoggingProperties.ContextPolicy.FULL
                    ? describe(value) : "***";
            result.add(key + "=\"" + text + "\"");
        }
        return result.toString();
    }

    // A user can paste a credential into any field, including an approved one.
    private String describe(Object value) {
        if (value instanceof String text) {
            return "text,blank=" + text.isBlank() + ",outerWhitespace=" + !text.equals(text.strip());
        }
        return "uuid";
    }

    public void technical(Exception ex, HttpStatusCode status, ErrorCode code, WebRequest request) {
        Object handler = request.getAttribute(HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE,
                RequestAttributes.SCOPE_REQUEST);
        String operation = handler instanceof HandlerMethod method ? method.getMethod().getName() : "unknown";
        log.error("HTTP {} code={} exception={} handler={}\n{}", status.value(), code.value(),
                ex.getClass().getName(), operation, trace(ex));
    }

    String trace(Throwable error) {
        var trace = new StringBuilder();
        append(trace, error, Collections.newSetFromMap(new IdentityHashMap<>()));
        return trace.toString();
    }

    // Driver text can include SQL, parameters or connection details.
    private String safeDiagnostic(Throwable error) {
        if (error instanceof SQLException sql) {
            String state = sql.getSQLState();
            return state != null && SQL_STATE.matcher(state).matches() ? "SQLSTATE " + state : "";
        }
        if (error instanceof SocketTimeoutException && "Read timed out".equals(error.getMessage())) {
            return "Read timed out";
        }
        if (error instanceof ConnectException && "Connection refused".equals(error.getMessage())) {
            return "Connection refused";
        }
        return "";
    }

    private void append(StringBuilder trace, Throwable error, Set<Throwable> visited) {
        if (!visited.add(error)) {
            trace.append("[already visited]\n");
            return;
        }
        trace.append(error.getClass().getName());
        if (settings.stacktracePolicy() == LoggingProperties.StacktracePolicy.FULL) {
            String diagnostic = safeDiagnostic(error);
            if (!diagnostic.isEmpty()) {
                trace.append(": ").append(diagnostic);
            }
        }
        trace.append('\n');
        for (StackTraceElement frame : error.getStackTrace()) {
            // File, module and class loader labels may contain externally supplied text.
            if (JAVA_NAME.matcher(frame.getClassName()).matches()
                    && JAVA_NAME.matcher(frame.getMethodName()).matches()) {
                trace.append("\tat ").append(frame.getClassName()).append('.')
                        .append(frame.getMethodName()).append(':').append(frame.getLineNumber()).append('\n');
            } else {
                trace.append("\tat [unavailable]\n");
            }
        }
        for (Throwable suppressed : error.getSuppressed()) {
            trace.append("Suppressed: ");
            append(trace, suppressed, visited);
        }
        if (error.getCause() != null) {
            trace.append("Caused by: ");
            append(trace, error.getCause(), visited);
        }
    }
}
