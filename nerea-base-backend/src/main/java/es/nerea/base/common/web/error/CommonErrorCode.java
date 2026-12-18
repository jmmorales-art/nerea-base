package es.nerea.base.common.web.error;

import es.nerea.base.common.application.exception.ErrorCode;

public enum CommonErrorCode implements ErrorCode {

    INVALID_REQUEST("INVALID_REQUEST"),
    HTTP_ERROR("HTTP_ERROR"),
    UNAUTHORIZED("UNAUTHORIZED"),
    FORBIDDEN("FORBIDDEN"),
    REQUEST_TIMEOUT("REQUEST_TIMEOUT"),
    CONFLICT("CONFLICT"),
    GONE("GONE"),
    PRECONDITION_FAILED("PRECONDITION_FAILED"),
    UNPROCESSABLE_CONTENT("UNPROCESSABLE_CONTENT"),
    TOO_MANY_REQUESTS("TOO_MANY_REQUESTS"),
    MALFORMED_REQUEST("MALFORMED_REQUEST"),
    MISSING_PARAMETER("MISSING_PARAMETER"),
    INVALID_PARAMETER("INVALID_PARAMETER"),
    VALIDATION_ERROR("VALIDATION_ERROR"),
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND"),
    METHOD_NOT_ALLOWED("METHOD_NOT_ALLOWED"),
    NOT_ACCEPTABLE("NOT_ACCEPTABLE"),
    PAYLOAD_TOO_LARGE("PAYLOAD_TOO_LARGE"),
    UNSUPPORTED_MEDIA_TYPE("UNSUPPORTED_MEDIA_TYPE"),
    INTERNAL_ERROR("INTERNAL_ERROR");

    private final String value;

    CommonErrorCode(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }

    @Override
    public String messageKey() {
        return "common." + value;
    }
}
