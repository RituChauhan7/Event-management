// src/main/java/com/example/event_management/controller/PublicEventController.java
package com.example.event_management.controller;
import com.example.event_management.model.Event;
import com.example.event_management.service.EventRegistrationService;
import com.example.event_management.service.EventService;
import com.example.event_management.service.UserService;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Optional;

@Controller
public class EventPublicController {

    private final EventService eventService;
     private final EventRegistrationService registrationService;
    private final UserService userService;


    public EventPublicController(EventService eventService ,
                                 EventRegistrationService registrationService,
                                 UserService userService) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.userService = userService;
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

    // Map<String, String> categoryColors = new HashMap<>();
    // categoryColors.put("Music", "#ff7675");
    // categoryColors.put("Art", "#6c5ce7");
    // categoryColors.put("Tech", "#0984e3");
    // categoryColors.put("Sports", "#00b894");
    // categoryColors.put("Education", "#fdcb6e");
    // categoryColors.put("Workshop", "#e17055");
    // categoryColors.put("Festival", "#e84393");

    // model.addAttribute("categoryColors", categoryColors);

    return "events";
}




    // Public event details
    @GetMapping("/events/{id}")
    public String eventDetails(@PathVariable Long id,
                                Principal principal,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        Optional<Event> eventOpt = eventService.findById(id);

        if (eventOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Event not found");
            return "redirect:/events";
        }

        Event event = eventOpt.get();
        model.addAttribute("event", event);

          // Count of registrations
        Long total = registrationService.countRegistrations(id);
        model.addAttribute("totalRegistrations", total);

        // Default
        boolean isRegistered = false;
        
         // If logged in → check registration
        if (principal != null) {
            Long userId = userService.findByEmail(principal.getName()).getId();
            isRegistered = registrationService.isRegistered(userId, id);
        }

        model.addAttribute("isRegistered", isRegistered);

        return "events/details";   // templates/events/details-user.html
    }
    
}
