package com.example.event_management.controller;

import com.example.event_management.model.Event;
import com.example.event_management.service.EventService;
import com.example.event_management.service.UserService;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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

    // Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        Long organizerId = userService.findByEmail(principal.getName()).getId();
        model.addAttribute("events", eventService.findByOrganizerId(organizerId));
        return "organizer-dashboard";
    }

    // List events page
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
public String createEvent(@ModelAttribute("event") Event event,
                          @RequestParam("imageFile") MultipartFile imageFile,
                          Principal principal,
                          RedirectAttributes redirectAttributes) {

    try {
        if (!imageFile.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            Path uploadDir = Paths.get("uploads");
            Files.createDirectories(uploadDir); // make sure folder exists
            Files.write(uploadDir.resolve(fileName), imageFile.getBytes());

            event.setImagePath(fileName);   // IMPORTANT — saves in DB
        }
    } catch (Exception e) {
        e.printStackTrace();
    }

    // Organizer ID
    Long organizerId = userService.findByEmail(principal.getName()).getId();
    event.setOrganizerId(organizerId);

    // Default category
    if (event.getCategory() == null || event.getCategory().isEmpty()) {
        event.setCategory("General");
    }

    eventService.save(event);

    redirectAttributes.addFlashAttribute("success", "Event created successfully!");
    return "redirect:/organizer/events";
}


    // Edit form
    @GetMapping("/events/edit/{id}")
    public String editForm(@PathVariable Long id,
                           Model model,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {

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

        model.addAttribute("event", event);
        return "events/edit";
    }

    // Edit submit
    @PostMapping("/events/edit/{id}")
    public String updateEvent(@PathVariable Long id,
                              @Valid @ModelAttribute("event") Event formEvent,
                              BindingResult bindingResult,
                              @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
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
            redirectAttributes.addFlashAttribute("event", formEvent);
            return "redirect:/organizer/events/edit/" + id;
        }

        // Update fields
        existing.setTitle(formEvent.getTitle());
        existing.setDescription(formEvent.getDescription());
        existing.setLocation(formEvent.getLocation());
        existing.setStartAt(formEvent.getStartAt());
        existing.setEndAt(formEvent.getEndAt());
        existing.setCapacity(formEvent.getCapacity());
        existing.setCategory(formEvent.getCategory());

        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
                Path uploadPath = Paths.get("uploads/" + fileName);
                Files.write(uploadPath, imageFile.getBytes());
                existing.setImagePath(fileName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        eventService.save(existing);
        redirectAttributes.addFlashAttribute("success", "Event updated successfully!");
        return "redirect:/organizer/events";
    }

    // View event details
    @GetMapping("/events/{id}")
    public String details(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Event event = eventService.findById(id).orElse(null);
        if (event == null) {
            redirectAttributes.addFlashAttribute("error", "Event not found");
            return "redirect:/organizer/events";
        }
        model.addAttribute("event", event);
        return "events/details";
    }

    // Delete event
    @PostMapping("/events/delete/{id}")
    public String deleteEvent(@PathVariable Long id,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {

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
        redirectAttributes.addFlashAttribute("success", "Event deleted successfully!");
        return "redirect:/organizer/events";
    }
}
