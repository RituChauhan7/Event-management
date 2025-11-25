package com.example.event_management.controller;

import com.example.event_management.service.EventRegistrationService;
import com.example.event_management.service.EventService;
import com.example.event_management.service.UserService;

import com.example.event_management.model.Event;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import java.security.Principal;



@Controller
public class EventRegistrationController {

    private final EventRegistrationService registrationService;
    private final EventService eventService;
    private final UserService userService;

    public EventRegistrationController(EventRegistrationService registrationService,
                                       EventService eventService,
                                       UserService userService) {
        this.registrationService = registrationService;
        this.eventService = eventService;
        this.userService = userService;
    }

    // Handle "Register" button click
    @PostMapping("/events/{eventId}/register")
    public String register(@PathVariable Long eventId,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {

        Event event = eventService.findById(eventId).orElse(null);

        
        if (event == null) {
            redirectAttributes.addFlashAttribute("error", "Event not found.");
            return "redirect:/events";
        }

        Long userId = userService.findByEmail(principal.getName()).getId();

        // Prevent duplicate registrations
        if (registrationService.isRegistered(userId, eventId)) {
            redirectAttributes.addFlashAttribute("info", "You are already registered!");
            return "redirect:/events/" + eventId;
        }

        registrationService.register(userId, eventId);

        redirectAttributes.addFlashAttribute("success", "Successfully registered for the event!");
        return "redirect:/events/" + eventId;
        
        
    }




}
