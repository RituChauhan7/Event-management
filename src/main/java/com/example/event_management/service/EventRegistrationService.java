package com.example.event_management.service;

public interface EventRegistrationService {

    boolean isRegistered(Long userId, Long eventId);
       

    void register(Long userId, Long eventId);

    Long countRegistrations(Long eventId);
}
