package com.example.split.expense.dtos;

import com.example.split.expense.annotations.PasswordValidation;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePasswordDto {

    @NotBlank(message = "Old Password cannot be blank")
    private String currentPassword;

    @NotBlank(message = "New Password cannot be blank")
    @PasswordValidation
    private String newPassword;


}
