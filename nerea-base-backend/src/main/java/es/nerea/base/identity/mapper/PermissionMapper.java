package es.nerea.base.identity.mapper;

import es.nerea.base.identity.entity.permission.PermissionEntity;
import es.nerea.base.identity.permission.Permission;

public final class PermissionMapper {

    private PermissionMapper() {
    }

    public static Permission toDomain(PermissionEntity entity) {
        if (entity == null) {
            return null;
        }

        Permission permission = new Permission();

        permission.setId(entity.getId());
        permission.setName(entity.getName());
        permission.setDescription(entity.getDescription());

        return permission;
    }

    public static PermissionEntity toEntity(Permission domain) {
        if (domain == null) {
            return null;
        }

        PermissionEntity entity = new PermissionEntity();

        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());

        return entity;
    }
}