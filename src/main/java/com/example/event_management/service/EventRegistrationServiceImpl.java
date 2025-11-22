package com.example.event_management.service;

import com.example.event_management.model.EventRegistration;
import com.example.event_management.repository.EventRegistrationRepository;

import java.util.List;

// import com.example.event_management.service.EventRegistrationService;
import org.springframework.stereotype.Service;

@Service
public class EventRegistrationServiceImpl implements EventRegistrationService {

    private final EventRegistrationRepository repo;

    public EventRegistrationServiceImpl(EventRegistrationRepository repo) {
        this.repo = repo;
    }

    @Override
    public boolean isRegistered(Long userId, Long eventId) {
        return repo.existsByUserIdAndEventId(userId, eventId);
    }

    @Override
    public void register(Long userId, Long eventId) {
        if (!isRegistered(userId, eventId)) {
            EventRegistration reg = new EventRegistration();
            reg.setUserId(userId);
            reg.setEventId(eventId);
            repo.save(reg);
        }
    }

    @Override
    public Long countRegistrations(Long eventId) {
        return repo.countByEventId(eventId);
    }

    @Override
    public List<EventRegistration> getRegistrationsForEvent(Long eventId) {
        return repo.findByEventId(eventId);
    }

}
