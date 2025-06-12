package com.example.split.expense.events;

import lombok.Data;

@Data
public class PasswordResetEvent {

    private final String email;
    private final String resetPasswordToken;

}
