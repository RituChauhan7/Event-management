package com.example.event_management.controller;

import com.example.event_management.model.User;
import com.example.event_management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    // @GetMapping("/home")
    // public String home() {
    //     return "index";
    // }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value="error", required=false) String error,
                            Model model) {
        if (error != null) model.addAttribute("error", "Invalid email or password");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    @PostMapping("/register")
    public String registerUser(@RequestParam String name,
                               @RequestParam String email,
                               @RequestParam String password) {
        User u = User.builder()
               .name(name)
               .email(email)
               .password(passwordEncoder.encode(password))
               .role("ROLE_USER")


               .build();
        userRepository.save(u);
        return "redirect:/login?registered";
    }
}
