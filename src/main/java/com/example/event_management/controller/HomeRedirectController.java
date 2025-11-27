package com.example.event_management.controller;

import com.example.event_management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
@Controller
public class HomeRedirectController {

    @Autowired
    private UserService userService;

    @GetMapping("/home-redirect")
    public String homeRedirect(Principal principal) {

        if (principal == null) {
            return "redirect:/";  // Public home
        }

        String role = userService.findByEmail(principal.getName()).getRole();

        if (role.equals("ROLE_ADMIN")) return "redirect:/admin/dashboard";
        if (role.equals("ROLE_ORGANIZER")) return "redirect:/organizer/dashboard";

        return "redirect:/user/dashboard";  // user
    }
}
