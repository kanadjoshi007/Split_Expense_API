package com.example.split.expense.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

//    @Value("${spring.mail.username}")
    private String fromEmail="kanadjoshi007@gmail.com";
    private final JavaMailSender mailSender;

    public void sendPasswordResetEmail(String toEmail, String resetPasswordToken){

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            String resetLink = "http://localhost:8080/reset?token=" + resetPasswordToken;

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Password Reset Request");

            // HTML Email Content
            String content = """
                <html>
                    <body>
                        <h2>Password Reset</h2>
                        <p>Click the link below to reset your password:</p>
                        <a href="%s">Reset Password</a>
                        <p>This link will expire in 30 minutes.</p>
                    </body>
                </html>
                """.formatted(resetLink);

            helper.setText(content, true); // true = isHTML

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }

    }

}
