package com.example.split.expense.controllers;

import com.example.split.expense.dtos.*;
import com.example.split.expense.entities.RefreshToken;
import com.example.split.expense.entities.User;
import com.example.split.expense.enums.OperationStatus;
import com.example.split.expense.services.AuthService;
import com.example.split.expense.services.JwtRefreshTokenService;
import com.example.split.expense.services.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final JwtRefreshTokenService jwtRefreshTokenService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/signup")
    public ResponseDTO<?> register(@Valid @RequestBody RegisterRequestDto registerRequestDto) {

        authService.registerUser(registerRequestDto);
        return ResponseDTO.builder()
                .status(OperationStatus.SUCCESS)
                .message("User Registration Successfully.")
                .build();
    }

    @PostMapping("/login")
    public ResponseDTO<Map<String, String>> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {

        User authenticatedUser = authService.authenticate(loginRequestDto);
        String refreshToken = jwtRefreshTokenService.generateRefreshToken(authenticatedUser);
        String token = jwtService.generateToken(authenticatedUser);

        Map<String, String> tokens = new HashMap<>();
        tokens.put("Access-Token", token);
        tokens.put("Refresh-Token", refreshToken);

        return ResponseDTO.<Map<String, String>>builder()
                .status(OperationStatus.SUCCESS)
                .message("User Logged in Successfully.")
                .data("tokens", tokens)
                .build();
    }

    @PostMapping("/refresh")
    public ResponseDTO<String> refreshAccessToken(@RequestHeader("RefreshToken") String refreshToken) {

        String accessToken = jwtRefreshTokenService.generateAccessTokenFromRefreshToken(refreshToken);

        return ResponseDTO.<String>builder()
                .status(OperationStatus.SUCCESS)
                .message("Token generated successfully")
                .data("Access-Token", accessToken)
                .build();
    }

    @PostMapping("/logout")
    public ResponseDTO<?> logout(@RequestHeader("RefreshToken") String refreshToken) {
        authService.logoutUser(refreshToken);

        return ResponseDTO.builder()
                .status(OperationStatus.SUCCESS)
                .message("User Logged-out Successfully.")
                .build();
    }

    @PutMapping("/forgot")
    public ResponseDTO<?> forgotPassword(@Email String email) {

        authService.initiatePasswordReset(email);

        return ResponseDTO.builder()
                .status(OperationStatus.SUCCESS)
                .message("Mail sent Successfully on your email.")
                .build();
    }

    @PutMapping("/reset")
    public ResponseDTO<?> resetPassowrd(@Valid @RequestBody ResetPasswordDto resetPasswordDto) {

        authService.resetPassowrd(resetPasswordDto.getResetPasswordToken(), resetPasswordDto.getPassword());

        return ResponseDTO.builder()
                .status(OperationStatus.SUCCESS)
                .message("Password reset Successfully.")
                .build();
    }

    @PostMapping("/change")
    public ResponseDTO<User> changePassowrd(Principal principal, @Valid @RequestBody ChangePasswordDto changePasswordDto) {

        LoginRequestDto loginRequestDto = new LoginRequestDto();
        loginRequestDto.setEmail(principal.getName());
        loginRequestDto.setPassword(changePasswordDto.getNewPassword());

        User user = authService.authenticate(loginRequestDto);
        authService.changePassword(user, changePasswordDto.getNewPassword());
    }

//    @DeleteMapping("/{id}")
//    public ResponseDTO<User> deleteUser(){
//
//    }
}
