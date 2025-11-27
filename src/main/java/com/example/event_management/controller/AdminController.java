package com.example.event_management.controller;

import com.example.event_management.service.EventService;
import com.example.event_management.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    @Autowired
private EventService eventService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    


    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getOnlyUsers());
        return "admin-users";
    }

    @GetMapping("/organizers")
    public String viewOrganizers(Model model) {
        model.addAttribute("organizers", userService.getOrganizers());
        return "admin-organizers";
    }

    @GetMapping("/events")
    public String allEvents(Model model) {
        model.addAttribute("events", eventService.findAll());
        return "events";   // Must exist
    }

    

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        var user = userService.findById(id)
                 .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole().equals("ROLE_ADMIN")) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete admin accounts");
            return "redirect:/admin/users";
        }

        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "User deleted successfully");
        return "redirect:/admin/users";
    }

    @PostMapping("/organizers/delete/{id}")
    public String deleteOrganizer(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        var user = userService.findById(id)
                 .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole().equals("ROLE_ADMIN")) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete admin accounts");
            return "redirect:/admin/organizers";
        }

        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "Organizer deleted successfully");
        return "redirect:/admin/organizers";
    }

    @PostMapping("/users/promote/{id}")
    public String promoteToOrganizer(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        var user = userService.findById(id)
                 .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole().equals("ROLE_ADMIN")) {
            redirectAttributes.addFlashAttribute("error", "Cannot modify admin roles");
            return "redirect:/admin/users";
        }
        if (user.getRole().equals("ROLE_ORGANIZER")) {
            redirectAttributes.addFlashAttribute("info", "User is already an organizer");
            return "redirect:/admin/users";
        }

        userService.updateRole(id, "ROLE_ORGANIZER");
        redirectAttributes.addFlashAttribute("success", "User promoted to organizer");

        return "redirect:/admin/users";
    }

    @PostMapping("/organizers/demote/{id}")
    public String demoteToUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        var user = userService.findById(id)
        .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole().equals("ROLE_ADMIN")) {
            redirectAttributes.addFlashAttribute("error", "Cannot modify admin roles");
            return "redirect:/admin/organizers";
        }

        userService.updateRole(id, "ROLE_USER");
        redirectAttributes.addFlashAttribute("success", "Organizer demoted to user");

        return "redirect:/admin/organizers";
    }

    @PostMapping("/users/{id}/role")
    public String updateRole(@PathVariable Long id,
                            @RequestParam String role,
                            RedirectAttributes redirectAttributes) {

        userService.updateRole(id, role);
        redirectAttributes.addFlashAttribute("success","Role updated successfully");
        return "redirect:/admin/users";
    }



}
