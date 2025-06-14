package com.example.split.expense.services;

import com.example.split.expense.exceptions.EmailSendingException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    @Value("${spring.mail.username}")
    private String fromEmail;

    private final JavaMailSender mailSender;

    public void sendPasswordResetEmail(String toEmail, String resetPasswordToken) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            String resetLink = "https://localhost:8080/reset";

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Password Reset Request");

            // HTML Email Content
            String htmlContent = """
                        <form action="%s" method="POST" style="display:none" id="resetForm">
                            <input type="hidden" name="token" value="%s" />
                            <button onclick=document.getElementById("resetForm").submit()">Reset Password</button>
                        </form>
                    """.formatted(resetLink, resetPasswordToken);

            helper.setText(htmlContent, true); // true = isHTML

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new EmailSendingException("Failed to send email");
        }
    }
}
