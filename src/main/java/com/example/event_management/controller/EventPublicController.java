// src/main/java/com/example/event_management/controller/PublicEventController.java
package com.example.event_management.controller;

import com.example.event_management.model.Event;

import com.example.event_management.service.EventService;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EventPublicController {

    private final EventService eventService;

    public EventPublicController(EventService eventService) {
        this.eventService = eventService;
    }

    // Public list of all events
  @GetMapping("/events")
public String listEvents(@RequestParam(required = false) String category,
                         @RequestParam(required = false) String search,
                         Model model) {

    List<Event> events = eventService.findAll();

    // filter by category
    if (category != null && !category.isEmpty()) {
        events = events.stream()
                .filter(e -> e.getCategory() != null &&
                             e.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    // filter by search text
    if (search != null && !search.isEmpty()) {
        events = events.stream()
                .filter(e -> e.getTitle().toLowerCase().contains(search.toLowerCase()))
                .toList();
    }

    model.addAttribute("events", events);
    model.addAttribute("selectedCategory", category);
    model.addAttribute("search", search);

    return "events";
}




    // Public event details
    @GetMapping("/events/{id}")
    public String eventDetails(@PathVariable Long id,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        var eventOpt = eventService.findById(id);

        if (eventOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Event not found");
            return "redirect:/events";
        }

        model.addAttribute("event", eventOpt.get());
        return "events/details";   // templates/events/details-user.html
    }
    
}
