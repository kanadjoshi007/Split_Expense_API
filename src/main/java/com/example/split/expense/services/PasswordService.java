package com.example.split.expense.services;

import com.example.split.expense.dtos.ChangePasswordDto;
import com.example.split.expense.entities.User;
import com.example.split.expense.events.PasswordResetEvent;
import com.example.split.expense.exceptions.InvalidTokenException;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final FriendService friendService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private static final Logger log = LoggerFactory.getLogger(PasswordService.class);

    @Transactional
    public void initiatePasswordReset(String email) {

        User user = userRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("User not found at forgot password."));
        String resetPasswordToken = UUID.randomUUID().toString();
        user.setResetPasswordToken(resetPasswordToken);
        user.setResetPasswordExpiry(Instant.now().plus(30, ChronoUnit.MINUTES));
        userRepository.save(user);

        applicationEventPublisher.publishEvent(new PasswordResetEvent(email, resetPasswordToken));

    }

    @Async
    @EventListener
//    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT) // Only send email if DB commit succeeds
//    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000))
    public void handlePasswordResetEvent(PasswordResetEvent event) {
        try {
            emailService.sendPasswordResetEmail(event.getEmail(), event.getResetPasswordToken());
        } catch (Exception ex) {
            log.error("Failed to send email for token: {}", event.getResetPasswordToken());
            throw ex; // Triggers retry
        }
    }

    @Transactional
    public void resetPassowrd(String resetPasswordToken, String newPassword) {

        User user = userRepository.findByResetPasswordToken(resetPasswordToken).orElseThrow(() -> new EntityNotFoundException("User not found for this reset password token."));

        if (user.getResetPasswordExpiry().isBefore(Instant.now())) {
            throw new InvalidTokenException("Token expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));

        // Invalidate token
        user.setResetPasswordToken(null);
        user.setResetPasswordExpiry(null);
        userRepository.save(user);
    }

    public boolean verifyPassword(ChangePasswordDto changePasswordDto){
        if (changePasswordDto.getNewPassword().equals(changePasswordDto.getCurrentPassword())) {
            throw new IllegalArgumentException("New password cannot be the same as old password");
        }
        return true;
    }

    @Transactional
    public void changePassword(String newPassword) {

        User user = friendService.getCurrentUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
