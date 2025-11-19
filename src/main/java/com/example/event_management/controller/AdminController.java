package com.example.event_management.controller;

import com.example.event_management.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalUsers = userService.findAll().stream()
                .filter(u -> u.getRole().equals("ROLE_USER"))
                .count();

        long totalOrganizers = userService.findAll().stream()
                .filter(u -> u.getRole().equals("ROLE_ORGANIZER"))
                .count();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalOrganizers", totalOrganizers);

        return "admin-dashboard";
    }
}
