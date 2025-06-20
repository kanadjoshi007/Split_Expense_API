package com.example.split.expense.controllers;

import com.example.split.expense.config.AuthUser;
import com.example.split.expense.dtos.*;
import com.example.split.expense.entities.User;
import com.example.split.expense.services.AuthService;
import com.example.split.expense.services.JwtRefreshTokenService;
import com.example.split.expense.services.JwtService;
import com.example.split.expense.services.PasswordService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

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
    public ResponseDTO<?> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {

        User authenticatedUser = authService.authenticate(loginRequestDto);
        String refreshToken = jwtRefreshTokenService.generateRefreshToken(authenticatedUser);
        String token = jwtService.generateToken(new AuthUser(authenticatedUser));

        Map<String, String> tokens = new HashMap<>();
        tokens.put("Access-Token", token);
        tokens.put("Refresh-Token", refreshToken);

        return ResponseDTO.success("User Logged in Successfully", "tokens", tokens, HttpStatus.OK);
    }

    @PostMapping("/public/refresh")
    public ResponseDTO<?> refreshAccessToken(@RequestHeader("RefreshToken") String refreshToken) {

        String accessToken = jwtRefreshTokenService.generateAccessTokenFromRefreshToken(refreshToken);
        return ResponseDTO.success("Token generated successfully", "Access-Token", accessToken, HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseDTO<?> logout() {

        authService.logoutUser();
        return ResponseDTO.success("User Logged-out Successfully", HttpStatus.NO_CONTENT);
    }

    @PostMapping("/public/forgot")
    public ResponseDTO<?> forgotPassword(@Email String email) {

        passwordService.initiatePasswordReset(email);
        return ResponseDTO.success("Mail sent Successfully on your email", HttpStatus.ACCEPTED);
    }

    @PatchMapping("/public/reset")
    public ResponseDTO<?> resetPassowrd(@Valid @RequestBody ResetPasswordDto resetPasswordDto) {

        passwordService.resetPassowrd(resetPasswordDto.getResetPasswordToken(), resetPasswordDto.getPassword());
        SecurityContextHolder.clearContext();
        return ResponseDTO.success("Password reset Successfully ! Please Login again !", HttpStatus.NO_CONTENT);
    }

    @PutMapping("/change")
    @PreAuthorize("@passwordService.verifyPassword(#changePasswordDto)")
    public ResponseDTO<?> changePassowrd(@Valid @RequestBody ChangePasswordDto changePasswordDto) {

        passwordService.changePassword(changePasswordDto.getNewPassword());
        return ResponseDTO.success("Password changed successfully", HttpStatus.OK);
    }
}
