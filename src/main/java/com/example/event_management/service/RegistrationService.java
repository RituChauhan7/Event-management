package com.example.event_management.service;

import com.example.event_management.model.Event;
import com.example.event_management.model.Registration;
import com.example.event_management.repository.EventRepository;
import com.example.event_management.repository.RegistrationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;

    public RegistrationService(RegistrationRepository registrationRepository,
                               EventRepository eventRepository) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
    }

    public Registration register(Long userId, Long eventId) {
        Optional<Event> ev = eventRepository.findById(eventId);
        if (ev.isEmpty()) {
            throw new IllegalArgumentException("Event not found");
        }

        Event event = ev.get();

        // Check capacity
        long registered = registrationRepository.countByEventId(eventId);
        if (event.getCapacity() != null && registered >= event.getCapacity()) {
            throw new IllegalStateException("Event is full");
        }

        // Prevent duplicate registration
        if (registrationRepository.findByEventIdAndUserId(eventId, userId).isPresent()) {
            throw new IllegalStateException("Already registered for this event");
        }

        Registration r = new Registration();
        r.setEvent(event);
        r.setUserId(userId);

        return registrationRepository.save(r);
    }

    public List<Registration> getRegistrationsForUser(Long userId) {
        return registrationRepository.findByUserId(userId);
    }

    public List<Registration> getRegistrationsForEvent(Long eventId) {
        return registrationRepository.findByEventId(eventId);
    }

    public Optional<Registration> findByEventAndUser(Long eventId, Long userId) {
        return registrationRepository.findByEventIdAndUserId(eventId, userId);
    }

    public void cancelRegistration(Long registrationId, Long userId) {
        Registration reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));

        if (!reg.getUserId().equals(userId)) {
            throw new SecurityException("Not allowed to cancel this registration");
        }

        registrationRepository.delete(reg);
    }
}
