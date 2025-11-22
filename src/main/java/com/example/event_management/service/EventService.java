package com.example.event_management.service;

import com.example.event_management.model.Event;

import java.util.List;
import java.util.Optional;

public interface EventService {

    Event save(Event event);

    Optional<Event> findById(Long id);

    List<Event> findAll();

    void deleteById(Long id);

    void cancelEvent(Long eventId);

    List<Event> findByOrganizerId(Long organizerId);

    List<Event> searchByTitle(String title);
    List<Event> findByCategory(String category);

    // boolean isRegistered(Long userId, Long eventId);
}
