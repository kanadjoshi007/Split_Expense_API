package com.example.split.expense.config;

import org.springframework.security.core.userdetails.User;

public class AuthUser extends User {

    private final Long userId;
    private final String email;

    public AuthUser(com.example.split.expense.entities.User user) {
        super(user.getEmail(), user.getPassword(), user.getAuthorities());
        this.userId = user.getId();
        this.email = user.getEmail();
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }
}
