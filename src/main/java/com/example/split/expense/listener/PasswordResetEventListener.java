package com.example.split.expense.listener;

import com.example.split.expense.events.PasswordResetEvent;
import com.example.split.expense.services.EmailService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@RequiredArgsConstructor
public class PasswordResetEventListener {

    private final EmailService emailService;
    private static final Logger log = LoggerFactory.getLogger(PasswordResetEventListener.class);

//    @Async
//    @TransactionalEventListener
//    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000))
    public void handlePasswordResetEvent(PasswordResetEvent event) {
        emailService.sendPasswordResetEmail(event.getEmail(), event.getResetPasswordToken());
    }
}
