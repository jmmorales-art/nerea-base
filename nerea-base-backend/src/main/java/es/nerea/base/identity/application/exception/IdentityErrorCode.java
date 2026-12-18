package es.nerea.base.identity.application.exception;

import es.nerea.base.common.application.exception.ErrorCode;

public enum IdentityErrorCode implements ErrorCode {

    USER_NOT_FOUND("USER_NOT_FOUND");

    private final String value;

    IdentityErrorCode(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }

    @Override
    public String messageKey() {
        return "identity." + value;
    }
}
