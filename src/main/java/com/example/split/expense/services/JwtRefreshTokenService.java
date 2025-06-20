package com.example.split.expense.services;

import com.example.split.expense.config.AuthUser;
import com.example.split.expense.entities.RefreshToken;
import com.example.split.expense.entities.User;
import com.example.split.expense.exceptions.InvalidTokenException;
import com.example.split.expense.repositories.RefreshTokenRepository;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtRefreshTokenService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final EntityManager entityManager;

    private static final Duration REFRESH_TOKEN_VALIDITY = Duration.ofDays(7);

    @Transactional
    public String generateRefreshToken(User user) {

        User managedUser = entityManager.merge(user);

        final String newToken = UUID.randomUUID().toString();

        RefreshToken getRefreshToken = refreshTokenRepository.findByUserId(user.getId());
        RefreshToken refreshToken;

        if(getRefreshToken != null) {
            refreshToken = getRefreshToken;
        }
        else{
            refreshToken = new RefreshToken();
        }
        refreshToken.setToken(newToken);
        refreshToken.setExpirationTime(LocalDateTime.now().plus(REFRESH_TOKEN_VALIDITY));
        refreshToken.setUser(managedUser);
        refreshTokenRepository.save(refreshToken);

        return newToken;
    }

    public String generateAccessTokenFromRefreshToken(String refreshToken) {

        User user = validateRefreshToken(refreshToken);
        String accessToken = jwtService.generateToken(new AuthUser(user));

        return accessToken;
    }

    public User validateRefreshToken(final String token) {

        RefreshToken refreshToken = refreshTokenRepository.findByTokenAndExpirationTimeAfter(token, LocalDateTime.now());

        if (refreshToken == null) {
            throw new InvalidTokenException("Refresh-token invalid");
        }
        return refreshToken.getUser();
    }
}
