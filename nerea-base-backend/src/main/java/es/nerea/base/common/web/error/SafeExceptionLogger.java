package es.nerea.base.common.web.error;

import es.nerea.base.common.application.exception.BusinessException;
import es.nerea.base.common.application.exception.ErrorCode;
import es.nerea.base.common.config.LoggingProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.HandlerMapping;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;

public final class SafeExceptionLogger {

    private static final Logger log = LoggerFactory.getLogger(SafeExceptionLogger.class);
    private static final List<String> FIELDS = List.of("userId", "username", "email");
    private final LoggingProperties settings;

    public SafeExceptionLogger(LoggingProperties settings) {
        this.settings = settings;
    }

    public void functional(BusinessException error, HttpStatusCode status) {
        if (log.isDebugEnabled()) {
            log.debug("HTTP {} code={} {}", status.value(), error.getErrorCode().value(), context(error.getContext()));
        }
    }

    String context(Map<String, Object> values) {
        if (settings.contextPolicy() == LoggingProperties.ContextPolicy.OMITTED) {
            return "";
        }
        var result = new StringJoiner(" ");
        for (String key : FIELDS) {
            Object value = values.get(key);
            if (!(value instanceof String || value instanceof UUID)) {
                continue;
            }
            String text = settings.contextPolicy() == LoggingProperties.ContextPolicy.FULL
                    ? escape(value.toString()) : "***";
            result.add(key + "=\"" + text + "\"");
        }
        return result.toString();
    }

    private String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t")
                .replaceAll("[\\p{Cntrl}\\p{Zl}\\p{Zp}]", "?");
    }

    public void technical(Exception ex, HttpStatusCode status, ErrorCode code, WebRequest request) {
        Object route = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE,
                RequestAttributes.SCOPE_REQUEST);
        log.error("HTTP {} code={} exception={} route={}\n{}", status.value(), code.value(),
                ex.getClass().getName(), route, trace(ex));
    }

    String trace(Throwable error) {
        var trace = new StringBuilder();
        append(trace, error, Collections.newSetFromMap(new IdentityHashMap<>()));
        return trace.toString();
    }

    // Return only reviewed literals. Driver text can include SQL, parameters or connection details.
    private String safeDiagnostic(Throwable error) {
        if (error instanceof SQLException sql) {
            return switch (sql.getSQLState()) {
                case "08001" -> "SQLSTATE 08001: unable to establish connection";
                case "08006" -> "SQLSTATE 08006: connection failure";
                case "23503" -> "SQLSTATE 23503: foreign key violation";
                case "23505" -> "SQLSTATE 23505: unique constraint violation";
                case "40001" -> "SQLSTATE 40001: serialization failure";
                case "40P01" -> "SQLSTATE 40P01: deadlock detected";
                case null, default -> "";
            };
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
            trace.append("\tat ").append(frame).append('\n');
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
