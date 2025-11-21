package com.example.event_management.service;

import com.example.event_management.model.Event;
import com.example.event_management.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository repo;

    public EventServiceImpl(EventRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Event> searchByTitle(String keyword) {
        return repo.findByTitleContainingIgnoreCase(keyword);
    }

    @Override
    public List<Event> findByCategory(String category) {
        return repo.findByCategory(category);
    }

    @Override
    public Event save(Event event) {
        return repo.save(event);
    }

    @Override
    public Optional<Event> findById(Long id) {
        return repo.findById(id);
    }

    @Override
    public List<Event> findAll() {
        return repo.findAll();
    }

    @Override
    public void deleteById(Long id) {
        repo.deleteById(id);
    }

    @Override
    public List<Event> findByOrganizerId(Long organizerId) {
        return repo.findByOrganizerId(organizerId);
    }
}
