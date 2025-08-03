package com.gensen.service;

import com.gensen.dto.PasswordDto;
import com.gensen.entity.Password;
import com.gensen.entity.User;
import com.gensen.repository.PasswordRepository;
import com.gensen.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PasswordService {

    @Autowired
    private PasswordRepository passwordRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.encryption.key}")
    private String encryptionKey;

    public List<PasswordDto> getUserPasswords(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        List<Password> passwords = passwordRepository.findByUserOrderByCreatedAtDesc(user);

        return passwords.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public void savePassword(PasswordDto passwordDto, String username) {
        System.out.println("🔍 PasswordService.savePassword iniciado...");

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado: " + username));

        System.out.println("👤 Usuário encontrado: " + user.getUsername());

        Password password = new Password();
        password.setSiteName(passwordDto.getSiteName());
        password.setSiteUrl(passwordDto.getSiteUrl());
        password.setEmail(passwordDto.getEmail());
        password.setUsername(passwordDto.getUsername());
        password.setEncryptedPassword(encrypt(passwordDto.getPassword()));
        password.setUser(user);
        password.setCreatedAt(LocalDateTime.now());
        password.setUpdatedAt(LocalDateTime.now());

        System.out.println("💾 Salvando senha no banco...");
        passwordRepository.save(password);
        System.out.println("✅ Senha salva no banco com sucesso!");
    }

    public void deletePassword(Long passwordId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        Password password = passwordRepository.findById(passwordId)
                .orElseThrow(() -> new RuntimeException("Senha não encontrada"));

        if (!password.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Acesso negado");
        }

        passwordRepository.delete(password);
    }

    private PasswordDto convertToDto(Password password) {
        PasswordDto dto = new PasswordDto();
        dto.setId(password.getId());
        dto.setSiteName(password.getSiteName());
        dto.setSiteUrl(password.getSiteUrl());
        dto.setEmail(password.getEmail());
        dto.setUsername(password.getUsername());
        dto.setPassword(decrypt(password.getEncryptedPassword()));
        return dto;
    }

    private String encrypt(String plainText) {
        try {
            String key = encryptionKey;
            if (key.length() > 16) {
                key = key.substring(0, 16);
            } else if (key.length() < 16) {
                key = String.format("%-16s", key);
            }

            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return Base64.getEncoder().encodeToString(cipher.doFinal(plainText.getBytes()));
        } catch (Exception e) {
            System.err.println("❌ Erro ao criptografar: " + e.getMessage());
            throw new RuntimeException("Erro ao criptografar senha", e);
        }
    }

    private String decrypt(String encryptedText) {
        try {
            String key = encryptionKey;
            if (key.length() > 16) {
                key = key.substring(0, 16);
            } else if (key.length() < 16) {
                key = String.format("%-16s", key);
            }

            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return new String(cipher.doFinal(Base64.getDecoder().decode(encryptedText)));
        } catch (Exception e) {
            System.err.println("❌ Erro ao descriptografar: " + e.getMessage());
            throw new RuntimeException("Erro ao descriptografar senha", e);
        }
    }
}