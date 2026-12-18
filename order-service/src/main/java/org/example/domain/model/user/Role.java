package org.example.domain.model.user;

import java.util.EnumSet;

public enum Role {
    USER(EnumSet.of(Permission.CAR_VIEW, Permission.ORDER_CREATE, Permission.ORDER_VIEW, Permission.TEST_DRIVE_VIEW)),
    MANAGER(EnumSet.of(Permission.CAR_VIEW, Permission.ORDER_VIEW, Permission.TEST_DRIVE_VIEW, Permission.TEST_DRIVE_MANAGE)),
    WAREHOUSE_ADMIN(EnumSet.of(Permission.PARTS_MANAGE, Permission.CAR_MANAGE, Permission.CAR_VIEW)),
    ADMIN(EnumSet.allOf(Permission.class));

    private final EnumSet<Permission> permissions;

    Role(EnumSet<Permission> permissions) {
        this.permissions = permissions;
    }

    public boolean hasPermission(Permission permission) {
        return permissions.contains(permission);
    }
}
