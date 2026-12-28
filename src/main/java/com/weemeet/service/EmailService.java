package com.weemeet.service;

import com.weemeet.model.MailConfig;
import com.weemeet.repository.MailConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Properties;

@Service
public class EmailService {

    @Autowired
    private MailConfigRepository mailConfigRepository;

    @Autowired(required = false)
    private JavaMailSender defaultMailSender;

    public void sendEmail(String to, String subject, String text) {
        System.out.println("==================================================");
        System.out.println("EMAIL TO: " + to);
        System.out.println("SUBJECT: " + subject);
        System.out.println("BODY:\n" + text);
        System.out.println("==================================================");

        try {
            Optional<MailConfig> configOpt = mailConfigRepository.findAll().stream().findFirst();
            if (configOpt.isPresent() && Boolean.TRUE.equals(configOpt.get().getEnabled())) {
                MailConfig cfg = configOpt.get();
                JavaMailSenderImpl sender = new JavaMailSenderImpl();
                sender.setHost(cfg.getHost());
                sender.setPort(cfg.getPort());
                if (cfg.getUsername() != null && !cfg.getUsername().isEmpty()) {
                    sender.setUsername(cfg.getUsername());
                }
                if (cfg.getPassword() != null && !cfg.getPassword().isEmpty()) {
                    sender.setPassword(cfg.getPassword());
                }

                Properties props = sender.getJavaMailProperties();
                props.put("mail.transport.protocol", "smtp");
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");

                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(cfg.getFromEmail() != null ? cfg.getFromEmail() : "noreply@weemeet.internal");
                message.setTo(to);
                message.setSubject(subject);
                message.setText(text);
                sender.send(message);
                System.out.println("Successfully sent email via database-configured SMTP server: " + cfg.getHost());
                return;
            }

            if (defaultMailSender != null) {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(to);
                message.setSubject(subject);
                message.setText(text);
                defaultMailSender.send(message);
            }
        } catch (Exception e) {
            System.err.println("Failed to send email via database SMTP config (logged above): " + e.getMessage());
        }
    }
}
