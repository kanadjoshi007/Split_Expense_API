package com.example.split.expense.services;

import com.example.split.expense.dtos.LoginRequestDto;
import com.example.split.expense.dtos.RegisterRequestDto;
import com.example.split.expense.entities.User;
import com.example.split.expense.enums.Role;
import com.example.split.expense.repositories.RefreshTokenRepository;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void registerUser(RegisterRequestDto registerRequestDto) {

        User user = new User();
        user.setEmail(registerRequestDto.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequestDto.getPassword()));
        user.setFirstName(registerRequestDto.getFirstName());
        user.setLastName(registerRequestDto.getLastName());
        user.setRole(Role.ROLE_FRIEND);
        userRepository.save(user);
    }

    @Transactional
    public void logoutUser(String refreshToken) {
        int deletedCount = refreshTokenRepository.deleteByToken(refreshToken);
        if (deletedCount == 0) {
            throw new IllegalArgumentException("Refresh token not found");
        }
    }

//    @RateLimiter(value = 5, duration = 1, unit = ChronoUnit.HOURS)
    public User authenticate(LoginRequestDto loginRequestDto) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getEmail(),
                        loginRequestDto.getPassword()
                )
        );
        return userRepository.findByEmail(loginRequestDto.getEmail()).orElseThrow(() -> new EntityNotFoundException("User not found ! at authenticate method"));
    }

    @Transactional
    public void deleteUser(Long id) {

        int deleted = userRepository.deleteUserById(id);
        if (deleted == 0) {
            throw new EntityNotFoundException("User not found with ID: " + id);
        }
    }
}