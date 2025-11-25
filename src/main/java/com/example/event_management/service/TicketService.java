package com.example.event_management.service;

import com.example.event_management.model.Event;
import com.example.event_management.model.EventRegistration;
import com.example.event_management.model.User;

public interface TicketService {

    
    String generateTicket(Event event, User user, EventRegistration registration);
}
