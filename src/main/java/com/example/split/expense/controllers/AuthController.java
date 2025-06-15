package com.example.split.expense.controllers;

import com.example.split.expense.dtos.*;
import com.example.split.expense.entities.User;
import com.example.split.expense.services.AuthService;
import com.example.split.expense.services.JwtRefreshTokenService;
import com.example.split.expense.services.JwtService;
import com.example.split.expense.services.PasswordService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final PasswordService passwordService;
    private final JwtRefreshTokenService jwtRefreshTokenService;

    @PostMapping("/public/signup")
    public ResponseDTO<?> register(@Valid @RequestBody RegisterRequestDto registerRequestDto) {

        authService.registerUser(registerRequestDto);
        return ResponseDTO.success("User Registration Successfully.", HttpStatus.CREATED);
    }

    @PostMapping("/public/login")
    public ResponseDTO<Map<String, String>> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {

        User authenticatedUser = authService.authenticate(loginRequestDto);
        String refreshToken = jwtRefreshTokenService.generateRefreshToken(authenticatedUser);
        String token = jwtService.generateToken(authenticatedUser);

        Map<String, String> tokens = new HashMap<>();
        tokens.put("Access-Token", token);
        tokens.put("Refresh-Token", refreshToken);

        return ResponseDTO.success("User Logged in Successfully", "tokens", tokens, HttpStatus.OK);
    }

    @PostMapping("public/refresh")
    public ResponseDTO<String> refreshAccessToken(@RequestHeader("RefreshToken") String refreshToken) {

        String accessToken = jwtRefreshTokenService.generateAccessTokenFromRefreshToken(refreshToken);
        return ResponseDTO.success("Token generated successfully", "Access-Token", accessToken, HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseDTO<?> logout(@RequestHeader("RefreshToken") String refreshToken) {

        authService.logoutUser(refreshToken);
        return ResponseDTO.success("User Logged-out Successfully", HttpStatus.NO_CONTENT);
    }

    @PostMapping("public/forgot")
    public ResponseDTO<?> forgotPassword(@Email String email) {

        passwordService.initiatePasswordReset(email);
        return ResponseDTO.success("Mail sent Successfully on your email", HttpStatus.ACCEPTED);
    }

    @PutMapping("public/reset")
    public ResponseDTO<?> resetPassowrd(@Valid @RequestBody ResetPasswordDto resetPasswordDto, @NotNull @RequestParam("token") String resetPasswordToken) {

        passwordService.resetPassowrd(resetPasswordToken, resetPasswordDto.getPassword());
        return ResponseDTO.success("Password reset Successfully", HttpStatus.NO_CONTENT);
    }

    @PutMapping("/change")
    public ResponseDTO<?> changePassowrd(Principal principal, @Valid @RequestBody ChangePasswordDto changePasswordDto) {

        if (changePasswordDto.getNewPassword().equals(changePasswordDto.getCurrentPassword())) {
            throw new IllegalArgumentException("New password cannot be the same as old password");
        }
        passwordService.changePassword(principal.getName(), changePasswordDto.getNewPassword());
        return ResponseDTO.success("Password changed successfully", HttpStatus.OK);
    }
}
