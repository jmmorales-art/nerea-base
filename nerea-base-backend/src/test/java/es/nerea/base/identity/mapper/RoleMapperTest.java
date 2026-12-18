package es.nerea.base.identity.mapper;

import es.nerea.base.identity.role.Role;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RoleMapperTest {

    @Test
    void preservesMappedFieldsInBothDirections() {
        var source = new Role();
        source.setId(UUID.randomUUID());
        source.setName("name");
        source.setDescription("description");

        var entity = RoleMapper.toEntity(source);
        var result = RoleMapper.toDomain(entity);

        assertEquals(source.getId(), entity.getId());
        assertEquals(source.getName(), entity.getName());
        assertEquals(source.getDescription(), entity.getDescription());
        assertEquals(source.getId(), result.getId());
        assertEquals(source.getName(), result.getName());
        assertEquals(source.getDescription(), result.getDescription());
    }

    @Test
    void preservesNullInBothDirections() {
        assertNull(RoleMapper.toEntity(null));
        assertNull(RoleMapper.toDomain(null));
    }
}
