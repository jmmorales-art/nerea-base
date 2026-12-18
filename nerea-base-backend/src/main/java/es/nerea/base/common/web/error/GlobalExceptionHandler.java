package es.nerea.base.common.web.error;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import static es.nerea.base.common.web.error.CommonErrorCode.*;

@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final ApiProblemDetails problems;
    private final SafeExceptionLogger diagnostics;

    public GlobalExceptionHandler(ApiProblemDetails problems, SafeExceptionLogger diagnostics) {
        this.problems = problems;
        this.diagnostics = diagnostics;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> unexpected(Exception ex, WebRequest request) {
        ResponseStatus declared = AnnotatedElementUtils.findMergedAnnotation(ex.getClass(), ResponseStatus.class);
        HttpStatus status = declared == null ? HttpStatus.INTERNAL_SERVER_ERROR : declared.code();
        return handleExceptionInternal(ex, null, new HttpHeaders(), status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        CommonErrorCode code = codeFor(ex, status);
        if (status.is5xxServerError()) {
            diagnostics.technical(ex, status, code, request);
        }
        var responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers);
        var problem = problems.create(status, code, LocaleContextHolder.getLocale(), responseHeaders);
        return super.handleExceptionInternal(ex, problem, responseHeaders, status, request);
    }

    private CommonErrorCode codeFor(Exception ex, HttpStatusCode status) {
        if (status.is5xxServerError()) {
            return INTERNAL_ERROR;
        }
        return switch (status.value()) {
            case 400 -> switch (ex) {
                case HttpMessageNotReadableException ignored -> MALFORMED_REQUEST;
                case MissingServletRequestParameterException ignored -> MISSING_PARAMETER;
                case MethodArgumentTypeMismatchException ignored -> INVALID_PARAMETER;
                case MethodArgumentNotValidException ignored -> VALIDATION_ERROR;
                case HandlerMethodValidationException ignored -> VALIDATION_ERROR;
                default -> INVALID_REQUEST;
            };
            case 401 -> UNAUTHORIZED;
            case 403 -> FORBIDDEN;
            case 404 -> RESOURCE_NOT_FOUND;
            case 405 -> METHOD_NOT_ALLOWED;
            case 406 -> NOT_ACCEPTABLE;
            case 408 -> REQUEST_TIMEOUT;
            case 409 -> CONFLICT;
            case 410 -> GONE;
            case 412 -> PRECONDITION_FAILED;
            case 413 -> PAYLOAD_TOO_LARGE;
            case 415 -> UNSUPPORTED_MEDIA_TYPE;
            case 422 -> UNPROCESSABLE_CONTENT;
            case 429 -> TOO_MANY_REQUESTS;
            default -> HTTP_ERROR;
        };
    }
}
