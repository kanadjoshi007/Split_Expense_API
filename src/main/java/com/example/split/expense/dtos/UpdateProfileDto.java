package com.example.split.expense.dtos;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileDto {

    @Nullable
    @Size(max = 50, message = "First name must be ≤ 50 characters")
    @Pattern(regexp = "^[A-Za-z '-]+$", message = "Invalid characters in first name")
    private String firstName;  // Prefer camelCase (Java convention)

    @Nullable
    @Size(max = 50, message = "First name must be ≤ 50 characters")
    @Pattern(regexp = "^[A-Za-z '-]+$", message = "Invalid characters in first name")
    private String lastName;

    @Nullable
    @Email(message = "Email should be in proper format")
    private String email;
}
