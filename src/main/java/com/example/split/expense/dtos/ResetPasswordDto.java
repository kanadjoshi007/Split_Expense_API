package com.example.split.expense.dtos;

import com.example.split.expense.annotations.PasswordValidation;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResetPasswordDto {

    @NotBlank(message = "Password cannot be blank")
    @PasswordValidation(message = "Password must contains minimum 1 letter (uppercase, lowercase, special character, digit")
    private String password;

    @NotBlank(message = "Token cannot be blank")
    private String resetPasswordToken;

}
