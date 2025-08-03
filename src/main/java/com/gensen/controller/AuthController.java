package com.gensen.controller;

import com.gensen.dto.UserRegistrationDto;
import com.gensen.entity.User;
import com.gensen.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String index(HttpSession session) {
        return session.getAttribute("currentUser") != null ? "redirect:/dashboard" : "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("error", "Usuário ou senha inválidos. Verifique se confirmou seu email.");
        }
        if (logout != null) {
            model.addAttribute("message", "Logout realizado com sucesso!");
        }
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {
        try {
            // CORREÇÃO: Usar userService ao invés de userRepository
            Optional<User> existingUserOpt = userService.findByUsername(username);

            if (existingUserOpt.isEmpty()) {
                model.addAttribute("error", "Usuário não encontrado. Verifique o nome de usuário ou registre-se.");
                return "login";
            }

            User existingUser = existingUserOpt.get();

            if (!existingUser.isEnabled()) {
                model.addAttribute("error", "Conta não verificada. Verifique seu email para confirmar seu cadastro.");
                return "login";
            }

            User user = userService.validateUser(username, password);

            if (user != null) {
                session.setAttribute("currentUser", user);
                return "redirect:/dashboard";
            } else {
                model.addAttribute("error", "Senha incorreta. Tente novamente.");
                return "login";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Erro no sistema: " + e.getMessage());
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    @ResponseBody
    public String register(@RequestBody UserRegistrationDto registrationDto) {
        try {
            userService.registerUser(registrationDto);
            return "SUCCESS";
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @GetMapping("/verify")
    public String verifyEmail(@RequestParam String token, Model model) {
        try {
            boolean isVerified = userService.verifyEmail(token);

            if (isVerified) {
                model.addAttribute("message", "Email verificado com sucesso! Você pode fazer login agora.");
                model.addAttribute("success", true);
                return "verification-success";
            } else {
                model.addAttribute("error", "Token inválido ou expirado. Tente se registrar novamente.");
                return "verification-error";
            }
        } catch (Exception e) {
            System.err.println("❌ Erro na verificação: " + e.getMessage());
            model.addAttribute("error", "Erro interno na verificação. Contate o suporte.");
            return "verification-error";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("username", currentUser.getUsername());
        return "dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }
}

