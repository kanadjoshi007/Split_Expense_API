package com.example.split.expense.enums;

import java.util.Set;

public enum Role {

    ROLE_FRIEND("FRIEND" ,
            Set.of(
                    "profile:read",
                    "profile:update",
                    "group:read",
                    "expense:read",
                    "expense:manage",
                    "friend:manage"
            )
    ),
    ROLE_ADMIN("ADMIN",
            Set.of(
                    "group:manage",
                    "expense:manage",
                    "user:manage",
                    "friend:manage"
            )
    );

    private final String name;
    private final Set<String> permissions;

    Role(String name,Set<String> permissions) {
        this.name = name;
        this.permissions = permissions;
    }

    public Set<String> getPermissions() {
        return permissions;
    }

}
