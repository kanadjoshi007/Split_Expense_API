package com.example.split.expense.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequestDto {

    private String firstName;
    private String lastName;

    @Email
    @NotBlank
    private String email;


    private String password;

}
