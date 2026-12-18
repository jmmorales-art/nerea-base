package es.nerea.base.identity.role;

import es.nerea.base.identity.permission.Permission;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Role {

    private UUID id;
    private String name;
    private String description;

    private Set<Permission> permissions = new HashSet<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public void setPermissions(Set<Permission> permissions) {
        this.permissions = permissions;
    }
}