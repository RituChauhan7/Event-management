package com.example.event_management.repository;

import com.example.event_management.model.EventRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {

    List<EventRegistration> findByUser_Id(Long userId);

    List<EventRegistration> findByEvent_Id(Long eventId);

    boolean existsByUser_IdAndEvent_Id(Long userId, Long eventId);

    Optional<EventRegistration> findByUser_IdAndEvent_Id(Long userId, Long eventId);

    long countByEvent_Id(Long eventId);
}
