package es.nerea.base.identity.mapper;

import es.nerea.base.identity.entity.role.RoleEntity;
import es.nerea.base.identity.role.Role;

public final class RoleMapper {

    private RoleMapper() {
    }

    public static Role toDomain(RoleEntity entity) {
        if (entity == null) {
            return null;
        }

        Role role = new Role();

        role.setId(entity.getId());
        role.setName(entity.getName());
        role.setDescription(entity.getDescription());

        return role;
    }

    public static RoleEntity toEntity(Role domain) {
        if (domain == null) {
            return null;
        }

        RoleEntity entity = new RoleEntity();

        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());

        return entity;
    }
}