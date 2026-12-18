package es.nerea.base.identity.application.exception;

import es.nerea.base.common.application.exception.BusinessException;

import java.util.Map;

public final class UserNotFoundException extends BusinessException {

    public UserNotFoundException() {
        super(IdentityErrorCode.USER_NOT_FOUND);
    }

    public UserNotFoundException(Map<String, Object> context) {
        super(IdentityErrorCode.USER_NOT_FOUND, context);
    }
}
