package com.example.split.expense.dtos;

import com.example.split.expense.annotations.PasswordValidation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequestDto {

    @NotBlank(message = "First name cannot be blank")
    @Size(max = 50, message = "First name must be ≤ 50 characters")
    @Pattern(regexp = "^[A-Za-z '-]+$", message = "Invalid characters in first name")
    private String firstName;  // Prefer camelCase (Java convention)

    @NotBlank(message = "Last name cannot be blank")
    @Size(max = 50, message = "First name must be ≤ 50 characters")
    @Pattern(regexp = "^[A-Za-z '-]+$", message = "Invalid characters in first name")
    private String lastName;

    @Email(message = "Email should be in proper format")
    private String email;

    @NotBlank(message = "Password cannot be blank")
    @PasswordValidation(message = "Password must contains minimum 1 letter (uppercase, lowercase, special character, digit")
    private String password;

}
