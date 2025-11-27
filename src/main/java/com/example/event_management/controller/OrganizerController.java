package com.example.event_management.controller;

import com.example.event_management.model.Event;
import com.example.event_management.model.EventRegistration;
import com.example.event_management.service.EventService;
import com.example.event_management.service.UserService;
import com.example.event_management.service.CategoryService;
import com.example.event_management.service.EventRegistrationService;
import com.example.event_management.model.User;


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
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/organizer")
public class OrganizerController {

    private final EventService eventService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final EventRegistrationService eventRegistrationService;

    public OrganizerController(EventService eventService, UserService userService, CategoryService categoryService, EventRegistrationService eventRegistrationService) {
        this.eventService = eventService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.eventRegistrationService = eventRegistrationService;
    }

    // List events page
    @GetMapping("/events")
    public String listEvents(Model model, Principal principal) {
        Long organizerId = userService.findByEmail(principal.getName()).getId();
        model.addAttribute("events", eventService.findByOrganizerId(organizerId));
        model.addAttribute("categories", categoryService.findAll());

        return "events/list";
    }

    // Create form
    @GetMapping("/events/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("event")) {
            model.addAttribute("event", new Event());
        }
        model.addAttribute("categories", categoryService.findAll());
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
                Files.createDirectories(uploadDir); 
                Files.write(uploadDir.resolve(fileName), imageFile.getBytes());

                event.setImagePath(fileName);   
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
        model.addAttribute("categories", categoryService.findAll());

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

    @GetMapping("/events/{id}/registrations")
    public String viewRegistrations(@PathVariable Long id,
                                    Model model,
                                    Principal principal,
                                    RedirectAttributes redirectAttributes) {

        // Validate event exists
        Event event = eventService.findById(id).orElse(null);
        if (event == null) {
            redirectAttributes.addFlashAttribute("error", "Event not found");
            return "redirect:/organizer/events";
        }

        // Validate organizer
        Long organizerId = userService.findByEmail(principal.getName()).getId();
        if (!organizerId.equals(event.getOrganizerId())) {
            redirectAttributes.addFlashAttribute("error", "Not authorized");
            return "redirect:/organizer/events";
        }

        // Get all registrations
        List<EventRegistration> registrations =
                eventRegistrationService.getRegistrationsForEvent(id);

        // Convert registrations → users
        List<User> participants = registrations.stream()
                .map(r -> r.getUser())  
                .collect(Collectors.toList());
        

        model.addAttribute("event", event);
        model.addAttribute("participants", participants);
        model.addAttribute("registrations", registrations);

        return "events/registrations";
    }

    @GetMapping("/events/{id}")
    public String eventDetails(@PathVariable Long id,
                            Model model,
                            Principal principal) {


        Event event = eventService.findById(id).orElse(null);

        if (event == null) {
            return "redirect:/events";
        }
        System.out.println("STATUS = " + event.getStatus());

        model.addAttribute("event", event);

        // total registrations
        Long totalRegistrations = eventRegistrationService.countRegistrations(id);
        model.addAttribute("totalRegistrations", totalRegistrations);

        // default — user NOT registered
        boolean isRegistered = false;
        model.addAttribute("isRegistered", false); // default


        // if user logged in → check
        if (principal != null) {
            Long userId = userService.findByEmail(principal.getName()).getId();
            isRegistered = eventRegistrationService.isRegistered(userId, id);
        }

        // ALWAYS add isRegistered to the model
        model.addAttribute("isRegistered", isRegistered);

        return "events/details";
    }


    @PostMapping("/events/{id}/cancel")
    public String cancelEvent(@PathVariable Long id,
                            Model model,
                            Principal principal) {

        // 1) Cancel event
        eventService.cancelEvent(id);

        // 2) Fetch event again (after update)
        Event event = eventService.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        model.addAttribute("event", event);

        // 3) Add total registrations
        Long totalRegistrations = eventRegistrationService.countRegistrations(id);
        model.addAttribute("totalRegistrations", totalRegistrations);

        // 4) Add logged-in user ID
        Long userId = userService.findByEmail(principal.getName()).getId();
        model.addAttribute("userId", userId);

        // 5) Check if user is registered
        boolean isRegistered = eventRegistrationService.isRegistered(userId, id);
        model.addAttribute("isRegistered", isRegistered);

        // 6) Return details page
        return "events/details";
    }


}