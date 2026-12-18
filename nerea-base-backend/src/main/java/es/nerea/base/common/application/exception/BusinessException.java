package es.nerea.base.common.application.exception;

import java.util.Map;
import java.util.Objects;

public abstract class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Map<String, Object> context;

    protected BusinessException(ErrorCode errorCode) {
        this(errorCode, Map.of());
    }

    protected BusinessException(ErrorCode errorCode, Map<String, Object> context) {
        super(Objects.requireNonNull(errorCode).value());
        this.errorCode = errorCode;
        this.context = Map.copyOf(context);
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public Map<String, Object> getContext() {
        return context;
    }
}
