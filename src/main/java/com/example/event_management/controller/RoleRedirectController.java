package com.example.event_management.controller;

import com.example.event_management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
@Controller
public class RoleRedirectController {

    @Autowired
    private UserService userService;

    @GetMapping("/role-redirect")
    public String redirectAfterLogin(Principal principal) {

         if (principal == null) {
            return "redirect:/";
        }
        
        String email = principal.getName();
        String role = userService.findByEmail(email).getRole();

        switch (role) {
            case "ROLE_ADMIN":
                return "redirect:/admin/dashboard";

            case "ROLE_ORGANIZER":
                return "redirect:/organizer/dashboard";

            default:
                return "redirect:/user/dashboard";
        }
    }
}
