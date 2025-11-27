package com.example.event_management.service;

import com.example.event_management.model.EventRegistration;
import com.example.event_management.model.User;
import com.example.event_management.model.Event;
import com.example.event_management.repository.EventRegistrationRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class EventRegistrationServiceImpl implements EventRegistrationService {

    private final EventRegistrationRepository repo;
    private final EventService eventService;
    private final UserService userService;
    private final TicketService ticketService;

    public EventRegistrationServiceImpl(EventRegistrationRepository repo,
                                        EventService eventService,
                                        UserService userService,
                                        TicketService ticketService) {
        this.repo = repo;
        this.eventService = eventService;
        this.userService = userService;
        this.ticketService = ticketService;
    }

    @Override
    public boolean isRegistered(Long userId, Long eventId) {
        return repo.existsByUser_IdAndEvent_Id(userId, eventId);
    }

   @Override
    public void register(Long userId, Long eventId) {
        User user = userService.findById(userId).orElseThrow();
        Event event = eventService.findById(eventId).orElseThrow();



        if (isRegistered(userId, eventId)) {
            System.out.println("User already registered — skipping ticket creation");
            return;
        }

        if ("CANCELLED".equals(event.getStatus())) {
        throw new IllegalStateException("Cannot register for a cancelled event");
    }

    long registered = repo.countByEvent_Id(eventId);
    if (event.getCapacity() != null && registered >= event.getCapacity()) {
        throw new IllegalStateException("Event is full");
    }

    if (repo.findByUser_IdAndEvent_Id(userId, eventId).isPresent()) {
        throw new IllegalStateException("Already registered for this event");
    }


        EventRegistration reg = new EventRegistration();
        reg.setUser(user);
        reg.setEvent(event);
        reg.setRegisteredAt(LocalDateTime.now());

        reg = repo.save(reg); // important for ID
       

        String path = ticketService.generateTicket(event, user, reg);
        System.out.println("PATH FROM TICKET SERVICE = " + path);

        reg.setTicketPath(path);
        repo.save(reg);

        System.out.println("UPDATED REG WITH TICKET PATH");
        System.out.println("========== REGISTER END ==========\n");
    }



    @Override
    public Long countRegistrations(Long eventId) {
        return repo.countByEvent_Id(eventId);
    }

    @Override
    public List<EventRegistration> getRegistrationsForEvent(Long eventId) {
        return repo.findByEvent_Id(eventId);
    }

    @Override
    public EventRegistration getByUserAndEvent(Long userId, Long eventId) {
        return repo.findByUser_IdAndEvent_Id(userId, eventId)
                .orElse(null);  
    }

    @Override
        public List<EventRegistration> findByUserId(Long userId) {
            return repo.findByUser_Id(userId);
        }

        @Override
        public List<EventRegistration> getRegistrationsForUser(Long userId) {
            return repo.findByUser_Id(userId);
        }

        @Override
        public Optional<EventRegistration> findById(Long id) {
            return repo.findById(id);
        }

        @Override
        public void deleteById(Long id) {
            repo.deleteById(id);
        }      

}
