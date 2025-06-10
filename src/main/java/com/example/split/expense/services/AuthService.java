package com.example.split.expense.services;

import com.example.split.expense.dtos.LoginRequestDto;
import com.example.split.expense.dtos.RegisterRequestDto;
import com.example.split.expense.entities.User;
import com.example.split.expense.repositories.RefreshTokenRepository;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Transactional
    public void registerUser(RegisterRequestDto registerRequestDto){

        User user = new User();
        user.setEmail(registerRequestDto.getEmail());
        user.setPassword(registerRequestDto.getPassword());
        user.setFirstName(registerRequestDto.getFirstName());
        user.setLastName(registerRequestDto.getLastName());

        userRepository.save(user);
    }

    @Transactional
    public void logoutUser(String refreshToken){

        try {
            int deletedCount = refreshTokenRepository.deleteByToken(refreshToken);
            if (deletedCount == 0) {
                throw new IllegalArgumentException("Refresh token not found");
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Database error during logout", e);
        }
    }

    public void resetPassowrd(String resetPasswordToken, String newPassword){

        User user = userRepository.findByResetPasswordToken(resetPasswordToken).orElseThrow(()->new EntityNotFoundException("User not found at reset password."));
        user.setPassword(newPassword);
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(User user, String newPassword){

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public void initiatePasswordReset(String email){

        User user = userRepository.findByEmail(email).orElseThrow(()->new EntityNotFoundException("User not found at forgot password."));
        String resetPasswordToken = UUID.randomUUID().toString();
        user.setResetPasswordToken(resetPasswordToken);
        userRepository.save(user);

        emailService.sendPasswordResetEmail(
            email, resetPasswordToken
        );

    }

    public User authenticate(LoginRequestDto loginRequestDto){

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                    loginRequestDto.getEmail(),
                    loginRequestDto.getPassword()
            )
        );

        return userRepository.findByEmail(loginRequestDto.getEmail()).orElseThrow(()-> new EntityNotFoundException("User not found ! at authenticate method"));
    }
}
