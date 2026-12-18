package es.nerea.base.identity.web.error;

import es.nerea.base.common.web.error.ApiProblemDetails;
import es.nerea.base.common.web.error.SafeExceptionLogger;
import es.nerea.base.identity.application.exception.UserNotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;

@RestControllerAdvice
@Order(0)
public class IdentityExceptionHandler {

    private final ApiProblemDetails problems;
    private final SafeExceptionLogger diagnostics;

    public IdentityExceptionHandler(ApiProblemDetails problems, SafeExceptionLogger diagnostics) {
        this.problems = problems;
        this.diagnostics = diagnostics;
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ProblemDetail> userNotFound(UserNotFoundException exception, Locale locale) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        diagnostics.functional(exception, status, "userId", "username", "email");
        var headers = new HttpHeaders();
        var body = problems.create(status, exception.getErrorCode(), locale, headers);
        return new ResponseEntity<>(body, headers, status);
    }
}
