package com.example.event_management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class OrganizerController {
    @GetMapping("/organizer/dashboard")
    public String organizerDashboard() {
        return "organizer-dashboard";
    }
}
