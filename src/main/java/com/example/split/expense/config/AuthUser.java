package com.example.split.expense.config;

import org.springframework.security.core.userdetails.User;

public class AuthUser extends User {

    private final Long userId;

    public AuthUser(com.example.split.expense.entities.User user) {
        super(user.getEmail(), user.getPassword(), user.getAuthorities());
        this.userId = user.getId();
    }

    public Long getUserId() {
        return userId;
    }
}
