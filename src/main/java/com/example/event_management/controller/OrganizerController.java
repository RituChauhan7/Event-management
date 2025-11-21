package com.example.event_management.controller;

import com.example.event_management.model.Event;
import com.example.event_management.service.EventService;
import com.example.event_management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/organizer")
public class OrganizerController {

    private final EventService eventService;
    private final UserService userService;

    public OrganizerController(EventService eventService, UserService userService) {
        this.eventService = eventService;
        this.userService = userService;
    }

    // Dashboard - lists organizer's events
    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        Long organizerId = userService.findByEmail(principal.getName()).getId();
        model.addAttribute("events", eventService.findByOrganizerId(organizerId));
        return "organizer-dashboard";
    }

    // List all events for organizer (separate page)
    @GetMapping("/events")
    public String listEvents(Model model, Principal principal) {
        Long organizerId = userService.findByEmail(principal.getName()).getId();
        model.addAttribute("events", eventService.findByOrganizerId(organizerId));
        return "events/list";
    }

    // Create form
    @GetMapping("/events/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("event")) {
            model.addAttribute("event", new Event());
        }
        return "events/create";
    }

    // Create submit
    @PostMapping("/events/create")
    public String createEvent(@ModelAttribute("event") @Valid Event event,
                              BindingResult bindingResult,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            // Keep validation errors and form fields across redirect
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.event", bindingResult);
            redirectAttributes.addFlashAttribute("event", event);
            return "redirect:/organizer/events/create";
        }

        if (event.getCategory() == null || event.getCategory().isEmpty()) {
            event.setCategory("General");   // fallback (optional)
        }

        eventService.save(event);
        Long organizerId = userService.findByEmail(principal.getName()).getId();
        event.setOrganizerId(organizerId);
        eventService.save(event);
        redirectAttributes.addFlashAttribute("success", "Event created successfully");
        return "redirect:/organizer/events";
    }

    // Edit form
    @GetMapping("/events/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        Event event = eventService.findById(id).orElse(null);
        if (event == null) {
            redirectAttributes.addFlashAttribute("error", "Event not found");
            return "redirect:/organizer/events";
        }
        Long organizerId = userService.findByEmail(principal.getName()).getId();
        if (!organizerId.equals(event.getOrganizerId())) {
            redirectAttributes.addFlashAttribute("error", "Not authorized to edit this event");
            return "redirect:/organizer/events";
        }
        if (!model.containsAttribute("event")) {
            model.addAttribute("event", event);
        }
        return "events/edit";
    }

    // Edit submit
    @PostMapping("/events/edit/{id}")
    public String updateEvent(@PathVariable Long id,
                              @ModelAttribute("event") @Valid Event formEvent,
                              BindingResult bindingResult,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {

        Event existing = eventService.findById(id).orElse(null);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("error", "Event not found");
            return "redirect:/organizer/events";
        }

        Long organizerId = userService.findByEmail(principal.getName()).getId();
        if (!organizerId.equals(existing.getOrganizerId())) {
            redirectAttributes.addFlashAttribute("error", "Not authorized to edit this event");
            return "redirect:/organizer/events";
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.event", bindingResult);
            redirectAttributes.addFlashAttribute("event", formEvent);
            return "redirect:/organizer/events/edit/" + id;
        }

        // copy allowed fields
        existing.setTitle(formEvent.getTitle());
        existing.setDescription(formEvent.getDescription());
        existing.setLocation(formEvent.getLocation());
        existing.setStartAt(formEvent.getStartAt());
        existing.setEndAt(formEvent.getEndAt());
        existing.setCapacity(formEvent.getCapacity());

        eventService.save(existing);
        redirectAttributes.addFlashAttribute("success", "Event updated");
        return "redirect:/organizer/events";
    }

    // Details (view)
    @GetMapping("/events/{id}")
    public String details(@PathVariable Long id, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        Event event = eventService.findById(id).orElse(null);
        if (event == null) {
            redirectAttributes.addFlashAttribute("error", "Event not found");
            return "redirect:/organizer/events";
        }
        model.addAttribute("event", event);
        return "events/details";
    }

    // Delete
    @PostMapping("/events/delete/{id}")
    public String deleteEvent(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        Event existing = eventService.findById(id).orElse(null);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("error", "Event not found");
            return "redirect:/organizer/events";
        }

        Long organizerId = userService.findByEmail(principal.getName()).getId();
        if (!organizerId.equals(existing.getOrganizerId())) {
            redirectAttributes.addFlashAttribute("error", "Not authorized to delete this event");
            return "redirect:/organizer/events";
        }

        eventService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Event deleted");
        return "redirect:/organizer/events";
    }
}
