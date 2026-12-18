CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       username VARCHAR(100) NOT NULL,
                       email VARCHAR(255) NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       enabled BOOLEAN NOT NULL
);

CREATE TABLE roles (
                       id UUID PRIMARY KEY,
                       name VARCHAR(100) NOT NULL,
                       description VARCHAR(255)
);

CREATE TABLE permissions (
                             id UUID PRIMARY KEY,
                             name VARCHAR(100) NOT NULL,
                             description VARCHAR(255)
);

CREATE TABLE user_roles (
                            id UUID PRIMARY KEY,
                            user_id UUID NOT NULL,
                            role_id UUID NOT NULL,

                            CONSTRAINT uk_user_role
                                UNIQUE (user_id, role_id),

                            CONSTRAINT fk_user_roles_user
                                FOREIGN KEY (user_id)
                                    REFERENCES users (id),

                            CONSTRAINT fk_user_roles_role
                                FOREIGN KEY (role_id)
                                    REFERENCES roles (id)
);

CREATE TABLE role_permissions (
                                  id UUID PRIMARY KEY,
                                  role_id UUID NOT NULL,
                                  permission_id UUID NOT NULL,

                                  CONSTRAINT uk_role_permission
                                      UNIQUE (role_id, permission_id),

                                  CONSTRAINT fk_role_permissions_role
                                      FOREIGN KEY (role_id)
                                          REFERENCES roles (id),

                                  CONSTRAINT fk_role_permissions_permission
                                      FOREIGN KEY (permission_id)
                                          REFERENCES permissions (id)
);

CREATE UNIQUE INDEX uk_users_username
    ON users (username);

CREATE UNIQUE INDEX uk_users_email
    ON users (email);

CREATE UNIQUE INDEX uk_roles_name
    ON roles (name);

CREATE UNIQUE INDEX uk_permissions_name
    ON permissions (name);

CREATE INDEX idx_user_roles_user_id
    ON user_roles (user_id);

CREATE INDEX idx_user_roles_role_id
    ON user_roles (role_id);

CREATE INDEX idx_role_permissions_role_id
    ON role_permissions (role_id);

CREATE INDEX idx_role_permissions_permission_id
    ON role_permissions (permission_id);