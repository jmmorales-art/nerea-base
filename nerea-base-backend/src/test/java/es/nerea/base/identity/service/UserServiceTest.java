package es.nerea.base.identity.service;

import es.nerea.base.identity.application.exception.UserNotFoundException;
import es.nerea.base.identity.entity.user.UserEntity;
import es.nerea.base.identity.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private final UserRepository repository = mock(UserRepository.class);
    private final UserService service = new UserService(repository);
    private final UUID id = UUID.randomUUID();
    private final String username = "sample";
    private final String email = "sample@example.invalid";

    private UserEntity existingUser() {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(email);
        return user;
    }

    @Test
    void findsById() {
        when(repository.findById(id)).thenReturn(Optional.of(existingUser()));
        assertEquals(id, service.getById(id).getId());
    }

    @Test
    void missingById() {
        when(repository.findById(id)).thenReturn(Optional.empty());
        var error = assertThrows(UserNotFoundException.class, () -> service.getById(id));
        assertEquals("USER_NOT_FOUND", error.getMessage());
        assertEquals(id, error.getContext().get("userId"));
    }

    @Test
    void findsByUsername() {
        when(repository.findByUsername(username)).thenReturn(Optional.of(existingUser()));
        assertEquals(id, service.getByUsername(username).getId());
    }

    @Test
    void missingByUsername() {
        when(repository.findByUsername(username)).thenReturn(Optional.empty());
        var error = assertThrows(UserNotFoundException.class, () -> service.getByUsername(username));
        assertEquals("USER_NOT_FOUND", error.getMessage());
        assertEquals(username, error.getContext().get("username"));
    }

    @Test
    void findsByEmail() {
        when(repository.findByEmail(email)).thenReturn(Optional.of(existingUser()));
        assertEquals(id, service.getByEmail(email).getId());
    }

    @Test
    void missingByEmail() {
        when(repository.findByEmail(email)).thenReturn(Optional.empty());
        var error = assertThrows(UserNotFoundException.class, () -> service.getByEmail(email));
        assertEquals("USER_NOT_FOUND", error.getMessage());
        assertEquals(email, error.getContext().get("email"));
    }
}
