package com.example.event_management.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.event_management.service.UserService;
import com.example.event_management.service.EventRegistrationService;
import com.example.event_management.service.EventService;
import com.example.event_management.model.EventRegistration;
import com.example.event_management.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;

@Controller
public class DashboardController {

   @Autowired
    private EventRegistrationService eventRegistrationService;


     @Autowired
    private UserService userService;

    @Autowired
    private EventService eventService;

    @GetMapping("/admin/dashboard")
    public String adminDashboard() { 
        return "admin-dashboard"; 
    }
   

    @GetMapping("/organizer/dashboard")
   public String organizerDashboard(Model model, Principal principal) {

    // Get organizer user
    User user = userService.findByEmail(principal.getName());

    // Get events created by this organizer
    var events = eventService.findByOrganizerId(user.getId());

    model.addAttribute("events", events);

    return "organizer-dashboard";
}

   
    
    // @GetMapping("/user/dashboard")
    // public String userDashboard(Model model, Principal principal) {

    //     Long userId = userService.findByEmail(principal.getName()).getId();

    //     // Get events the user registered for
    //     List<EventRegistration> registrations = eventRegistrationService.findByUserId(userId);

    //     model.addAttribute("registrations", registrations);

    //     return "user-dashboard";
    // }
}

