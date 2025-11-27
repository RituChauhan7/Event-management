package com.example.event_management.service;

import java.util.List;
import java.util.Optional;

import com.example.event_management.model.EventRegistration;

public interface EventRegistrationService {

    boolean isRegistered(Long userId, Long eventId);
       

    void register(Long userId, Long eventId);

    Long countRegistrations(Long eventId);

    List<EventRegistration> getRegistrationsForEvent(Long eventId);

    EventRegistration getByUserAndEvent(Long userId, Long eventId);

    List<EventRegistration> findByUserId(Long userId);

    List<EventRegistration> getRegistrationsForUser(Long userId);

    Optional<EventRegistration> findById(Long id);

    void deleteById(Long id);


}
