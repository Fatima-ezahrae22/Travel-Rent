package com.travelrent.trip.controller;

import com.travelrent.trip.entity.Role;
import com.travelrent.trip.entity.User;
import com.travelrent.trip.enums.RoleName;
import com.travelrent.trip.repository.RoleRepository;
import com.travelrent.trip.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@ModelAttribute("user") User user, Model model) {

        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            model.addAttribute("error", "Username obligatoire !");
            return "signup";
        }

        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            model.addAttribute("error", "Email obligatoire !");
            return "signup";
        }

        if (user.getPassword() == null || user.getPassword().length() < 6) {
            model.addAttribute("error", "Mot de passe doit contenir au moins 6 caractères !");
            return "signup";
        }

        if (userRepository.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Username déjà utilisé !");
            return "signup";
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "Email déjà utilisé !");
            return "signup";
        }

        Role roleUser = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("ROLE_USER introuvable"));

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);
        user.getRoles().add(roleUser);

        userRepository.save(user);

        return "redirect:/login?signupSuccess";
    }

    @GetMapping("/redirect")
    public String redirect(Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) return "redirect:/admin/dashboard";
        return "redirect:/user/home";
    }
}
