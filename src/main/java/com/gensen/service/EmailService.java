package com.gensen.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.base-url}")
    private String baseUrl;

    public void sendVerificationEmail(String to, String token) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("🔐 GenSen - Confirme seu Email");

            String verificationLink = baseUrl + "/verify?token=" + token;

            message.setText(
                    "Olá!\n\n" +
                            "Obrigado por se registrar no GenSen! 🎉\n\n" +
                            "Para ativar sua conta, clique no link abaixo:\n" +
                            verificationLink + "\n\n" +
                            "⏰ Este link expira em 24 horas.\n\n" +
                            "Se você não se cadastrou no GenSen, ignore este email.\n\n" +
                            "Atenciosamente,\n" +
                            "Equipe GenSen 🔐"
            );

            mailSender.send(message);
            System.out.println("✅ Email de verificação enviado para: " + to);
        } catch (Exception e) {
            System.err.println("❌ Erro ao enviar email: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erro ao enviar email de verificação", e);
        }
    }
}

