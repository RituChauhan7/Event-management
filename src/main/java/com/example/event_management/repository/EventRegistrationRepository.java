package com.example.event_management.repository;

import com.example.event_management.model.EventRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {

    List<EventRegistration> findByEventId(Long eventId);

    // List<EventRegistration> findByUserId(Long userId);

    boolean existsByUserIdAndEventId(Long userId, Long eventId);
    long countByEventId(Long eventId);
    Optional<EventRegistration> findByUserIdAndEventId(Long userId, Long eventId);
}
