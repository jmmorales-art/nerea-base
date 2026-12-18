package es.nerea.base.identity.mapper;

import es.nerea.base.identity.permission.Permission;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PermissionMapperTest {

    @Test
    void preservesMappedFieldsInBothDirections() {
        var source = new Permission();
        source.setId(UUID.randomUUID());
        source.setName("name");
        source.setDescription("description");

        var entity = PermissionMapper.toEntity(source);
        var result = PermissionMapper.toDomain(entity);

        assertEquals(source.getId(), entity.getId());
        assertEquals(source.getName(), entity.getName());
        assertEquals(source.getDescription(), entity.getDescription());
        assertEquals(source.getId(), result.getId());
        assertEquals(source.getName(), result.getName());
        assertEquals(source.getDescription(), result.getDescription());
    }

    @Test
    void preservesNullInBothDirections() {
        assertNull(PermissionMapper.toEntity(null));
        assertNull(PermissionMapper.toDomain(null));
    }
}
