package com.example.event_management.repository;

import com.example.event_management.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByOrganizerId(Long organizerId);
    List<Event> findByCategory(String category);
    List<Event> findByTitleContainingIgnoreCase(String title);
    //  boolean existsByUserIdAndEventId(Long userId, Long eventId);
}
