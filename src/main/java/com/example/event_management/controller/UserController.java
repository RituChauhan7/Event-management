package com.example.event_management.controller;

import com.example.event_management.model.Event;
import com.example.event_management.service.EventService;
import com.example.event_management.service.EventRegistrationService;
import com.example.event_management.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;


@Controller
@RequestMapping("/user")
public class UserController {

    private final EventService eventService;
    private final EventRegistrationService eventRegistrationService;
    private final UserService userService;

    public UserController(EventService eventService,
                          EventRegistrationService eventRegistrationService,
                          UserService userService) {
        this.eventService = eventService;
        this.eventRegistrationService = eventRegistrationService;
        this.userService = userService;
    }

    // USER DASHBOARD
    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        Long userId = userService.findByEmail(principal.getName()).getId();
        var myRegs = eventRegistrationService.getRegistrationsForUser(userId);
        model.addAttribute("myRegs", myRegs);
        return "user-dashboard";
    }

    // USER EVENT LIST
    @GetMapping("/events")
    public String listEvents(Model model, Principal principal) {
        model.addAttribute("events", eventService.findAll());
        Long userId = userService.findByEmail(principal.getName()).getId();
        model.addAttribute("userId", userId);
        return "events/list-user";
    }

    // EVENT DETAILS
    @GetMapping("/events/{id}")
    public String details(@PathVariable Long id, Model model, Principal principal) {
        Event event = eventService.findById(id).orElseThrow();
        Long userId = userService.findByEmail(principal.getName()).getId();

         boolean registered = eventRegistrationService.getByUserAndEvent(userId, id) != null;
        long registeredCount = eventRegistrationService.countRegistrations(id);

        model.addAttribute("event", event);
        model.addAttribute("registered", registered);
        model.addAttribute("registeredCount", registeredCount);
        model.addAttribute("userId", userId);

        return "events/details";
    }

    // REGISTER
    @PostMapping("/events/register/{id}")
    public String register(@PathVariable Long id,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {

        Long userId = userService.findByEmail(principal.getName()).getId();
        try {
            eventRegistrationService.register(userId, id);
            redirectAttributes.addFlashAttribute("success", "Registered successfully");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/user/events/" + id;
    }

    @PostMapping("/registrations/cancel/{regId}")
    public String cancelRegistration(@PathVariable Long regId,
                                    Principal principal,
                                    RedirectAttributes redirectAttributes) {

        Long userId = userService.findByEmail(principal.getName()).getId();

        var reg = eventRegistrationService.findById(regId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));

        // Only allow user to cancel their OWN registration
        if (!reg.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        eventRegistrationService.deleteById(regId);

        redirectAttributes.addFlashAttribute("success", "Registration cancelled successfully");

        return "redirect:/user/dashboard";  
    }


}
