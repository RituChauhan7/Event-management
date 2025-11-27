package com.example.event_management.controller;

import com.example.event_management.model.EventRegistration;
import com.example.event_management.service.EventRegistrationService;
import com.example.event_management.service.UserService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;

@Controller
public class TicketController {

    private final EventRegistrationService registrationService;
    private final UserService userService;

    public TicketController(EventRegistrationService registrationService,
                            UserService userService) {
        this.registrationService = registrationService;
        this.userService = userService;
    }

    @GetMapping("/events/{eventId}/ticket")
    public ResponseEntity<Resource> downloadTicket(@PathVariable Long eventId,
                                                   Principal principal) throws Exception {

        if (principal == null) {
            return ResponseEntity.status(401).build();
        }

       

        Long userId = userService.findByEmail(principal.getName()).getId();
        EventRegistration reg = registrationService.getByUserAndEvent(userId, eventId);
        System.out.println("REG = " + reg);

        if (reg == null || reg.getTicketPath() == null) {
            return ResponseEntity.notFound().build();
        }

         if ("CANCELLED".equals(reg.getEvent().getStatus())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .header("Content-Type", "text/plain")
                    .body(null);  
        }



        Path path = Paths.get(reg.getTicketPath());
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        byte[] data = Files.readAllBytes(path);
        ByteArrayResource resource = new ByteArrayResource(data);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ticket-" + eventId + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(data.length)
                .body(resource);
    }

    @GetMapping("/events/ticket/{regId}")
    public ResponseEntity<?> downloadTicket(@PathVariable Long regId) {

        EventRegistration reg = registrationService.findById(regId)
                                .orElseThrow(() -> new RuntimeException("Registration not found"));;
        if (reg == null || reg.getTicketPath() == null)
            return ResponseEntity.notFound().build();

        Path path = Paths.get("tickets").resolve(reg.getTicketPath());

        if (!Files.exists(path))
            return ResponseEntity.notFound().build();

        byte[] fileBytes; 
        try {
            fileBytes = Files.readAllBytes(path);
        } catch (IOException e) {
            throw new RuntimeException("Error reading ticket file", e);
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + reg.getTicketPath())
                .body(fileBytes);
    }

}
