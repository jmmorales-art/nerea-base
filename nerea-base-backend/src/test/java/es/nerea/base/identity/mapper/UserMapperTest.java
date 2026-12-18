package es.nerea.base.identity.mapper;

import es.nerea.base.identity.user.User;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    @Test
    void preservesMappedFieldsInBothDirections() {
        var source = new User();
        source.setId(UUID.randomUUID());
        source.setUsername("username");
        source.setEmail("test@example.invalid");
        source.setPassword("synthetic-hash");
        source.setEnabled(true);

        var entity = UserMapper.toEntity(source);
        var result = UserMapper.toDomain(entity);

        assertEquals(source.getId(), entity.getId());
        assertEquals(source.getUsername(), entity.getUsername());
        assertEquals(source.getEmail(), entity.getEmail());
        assertEquals(source.getPassword(), entity.getPassword());
        assertTrue(entity.isEnabled());
        assertEquals(source.getId(), result.getId());
        assertEquals(source.getUsername(), result.getUsername());
        assertEquals(source.getEmail(), result.getEmail());
        assertEquals(source.getPassword(), result.getPassword());
        assertTrue(result.isEnabled());
    }

    @Test
    void preservesNullInBothDirections() {
        assertNull(UserMapper.toEntity(null));
        assertNull(UserMapper.toDomain(null));
    }
}
