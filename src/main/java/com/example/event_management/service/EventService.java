package com.example.event_management.service;

import com.example.event_management.model.Event;
import com.example.event_management.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository repo;

    public EventService(EventRepository repo) {
        this.repo = repo;
    }

    public Event save(Event event) {
        return repo.save(event);
    }

    public Optional<Event> findById(Long id) {
        return repo.findById(id);
    }

    public List<Event> findAll() {
        return repo.findAll();
    }

    public void deleteById(Long id) {
        repo.deleteById(id);
    }

    public List<Event> findByOrganizerId(Long organizerId) {
        return repo.findByOrganizerId(organizerId);
    }
}
