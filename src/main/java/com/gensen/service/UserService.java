package com.gensen.service;

import com.gensen.dto.UserRegistrationDto;
import com.gensen.entity.User;
import com.gensen.entity.VerificationToken;
import com.gensen.repository.UserRepository;
import com.gensen.repository.VerificationTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VerificationTokenRepository tokenRepository;

    @Autowired
    private EmailService emailService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public void registerUser(UserRegistrationDto registrationDto) {
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new RuntimeException("Username já existe");
        }

        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("Email já está cadastrado");
        }

        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        user.setEnabled(false); // Precisa verificar email

        user = userRepository.save(user);

        String token = UUID.randomUUID().toString();
        VerificationToken verificationToken = new VerificationToken(token, user);
        tokenRepository.save(verificationToken);

        emailService.sendVerificationEmail(user.getEmail(), token);

        System.out.println("✉️ Email de verificação enviado para: " + user.getEmail());
    }

    public boolean verifyEmail(String token) {
        System.out.println("🔍 Verificando token: " + token);

        VerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElse(null);

        if (verificationToken == null) {
            System.out.println("❌ Token não encontrado");
            return false;
        }

        if (verificationToken.isExpired()) {
            System.out.println("❌ Token expirado");
            tokenRepository.delete(verificationToken);
            return false;
        }

        User user = verificationToken.getUser();
        user.setEnabled(true);
        userRepository.save(user);

        tokenRepository.delete(verificationToken);

        System.out.println("✅ Email verificado com sucesso para: " + user.getUsername());
        return true;
    }

    public User validateUser(String username, String password) {
        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null && user.isEnabled() && passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }

        return null;
    }
}