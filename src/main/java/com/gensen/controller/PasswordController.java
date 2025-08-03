package com.gensen.controller;

import com.gensen.dto.PasswordDto;
import com.gensen.service.PasswordService;
import com.gensen.service.PasswordGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PasswordController {

    @Autowired
    private PasswordService passwordService;

    @Autowired
    private PasswordGeneratorService passwordGeneratorService;

    @GetMapping("/passwords")
    public ResponseEntity<List<PasswordDto>> getUserPasswords(HttpSession session) {
        try {
            Object currentUser = session.getAttribute("currentUser");
            if (currentUser == null) {
                return ResponseEntity.status(401).build();
            }

            com.gensen.entity.User user = (com.gensen.entity.User) currentUser;
            List<PasswordDto> passwords = passwordService.getUserPasswords(user.getUsername());
            return ResponseEntity.ok(passwords);
        } catch (Exception e) {
            System.err.println("❌ Erro ao buscar senhas: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/passwords")
    public ResponseEntity<String> savePassword(@RequestBody PasswordDto passwordDto, HttpSession session) {
        try {
            System.out.println("🔍 Recebendo requisição para salvar senha...");
            System.out.println("📄 Dados recebidos: " + passwordDto.getSiteName());

            Object currentUser = session.getAttribute("currentUser");
            if (currentUser == null) {
                System.err.println("❌ Usuário não está logado!");
                return ResponseEntity.status(401).body("Usuário não autorizado");
            }

            com.gensen.entity.User user = (com.gensen.entity.User) currentUser;
            System.out.println("👤 Usuário logado: " + user.getUsername());

            if (passwordDto.getSiteName() == null || passwordDto.getSiteName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Nome do site é obrigatório");
            }
            if (passwordDto.getEmail() == null || passwordDto.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Email é obrigatório");
            }
            if (passwordDto.getUsername() == null || passwordDto.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Username é obrigatório");
            }
            if (passwordDto.getPassword() == null || passwordDto.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Senha é obrigatória");
            }

            passwordService.savePassword(passwordDto, user.getUsername());
            System.out.println("✅ Senha salva com sucesso!");

            return ResponseEntity.ok("Senha salva com sucesso");
        } catch (Exception e) {
            System.err.println("❌ Erro ao salvar senha: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro interno: " + e.getMessage());
        }
    }

    @DeleteMapping("/passwords/{id}")
    public ResponseEntity<String> deletePassword(@PathVariable Long id, HttpSession session) {
        try {
            Object currentUser = session.getAttribute("currentUser");
            if (currentUser == null) {
                return ResponseEntity.status(401).body("Usuário não autorizado");
            }

            com.gensen.entity.User user = (com.gensen.entity.User) currentUser;
            passwordService.deletePassword(id, user.getUsername());
            return ResponseEntity.ok("Senha excluída com sucesso");
        } catch (Exception e) {
            System.err.println("❌ Erro ao excluir senha: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro interno: " + e.getMessage());
        }
    }

    @PostMapping("/generate-password")
    public ResponseEntity<Map<String, String>> generatePassword(@RequestBody Map<String, Object> request) {
        try {
            int length = (Integer) request.get("length");
            boolean includeUppercase = (Boolean) request.get("includeUppercase");
            boolean includeLowercase = (Boolean) request.get("includeLowercase");
            boolean includeNumbers = (Boolean) request.get("includeNumbers");
            boolean includeSymbols = (Boolean) request.get("includeSymbols");

            String password = passwordGeneratorService.generatePassword(
                    length, includeUppercase, includeLowercase, includeNumbers, includeSymbols
            );

            return ResponseEntity.ok(Map.of("password", password, "status", "success"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage(), "status", "error"));
        }
    }
}

