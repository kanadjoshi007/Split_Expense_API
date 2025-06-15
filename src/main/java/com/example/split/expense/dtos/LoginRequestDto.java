package com.example.split.expense.dtos;

import com.example.split.expense.annotations.PasswordValidation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDto {

    @Email(message = "Email should be in proper format")
    private String email;

    @NotBlank(message = "Password cannot be blank")
    @PasswordValidation
    private String password;

}
