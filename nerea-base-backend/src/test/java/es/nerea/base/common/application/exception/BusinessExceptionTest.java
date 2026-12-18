package es.nerea.base.common.application.exception;

import es.nerea.base.identity.application.exception.IdentityErrorCode;
import es.nerea.base.identity.application.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BusinessExceptionTest {

    @Test
    void contextIsOptionalAndCodeIsStable() {
        BusinessException error = new UserNotFoundException();
        assertSame(IdentityErrorCode.USER_NOT_FOUND, error.getErrorCode());
        assertEquals("USER_NOT_FOUND", error.getMessage());
        assertTrue(error.getContext().isEmpty());
    }

    @Test
    void takesAnImmutableSnapshot() {
        var original = new HashMap<String, Object>();
        original.put("username", " Sample ñ ");
        var error = new UserNotFoundException(original);
        original.clear();
        assertEquals(Map.of("username", " Sample ñ "), error.getContext());
        assertThrows(UnsupportedOperationException.class, () -> error.getContext().clear());
        assertFalse(error.getMessage().contains("Sample"));
    }

    @Test
    void rejectsMissingCodeAndNullValues() {
        assertThrows(NullPointerException.class, () -> new BusinessException(null) {});
        var context = new HashMap<String, Object>();
        context.put("email", null);
        assertThrows(NullPointerException.class, () -> new UserNotFoundException(context));
    }
}
