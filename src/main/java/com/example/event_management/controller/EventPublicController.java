package com.example.event_management.controller;

import com.example.event_management.service.EventService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EventPublicController {

    private final EventService eventService;

    public EventPublicController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/events")
    public String publicEvents(Model model) {
        model.addAttribute("events", eventService.findAll());
        return "events";   // templates/events.html
    }
}
