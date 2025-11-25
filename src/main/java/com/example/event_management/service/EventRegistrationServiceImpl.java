package com.example.event_management.service;

import com.example.event_management.model.EventRegistration;
import com.example.event_management.model.User;
import com.example.event_management.model.Event;
import com.example.event_management.repository.EventRegistrationRepository;

import java.util.List;


// import com.example.event_management.service.EventRegistrationService;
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
        return repo.existsByUserIdAndEventId(userId, eventId);
    }

   @Override
public void register(Long userId, Long eventId) {

    System.out.println("\n\n========== REGISTER CALLED ==========");

    System.out.println("ticketService = " + ticketService);

    if (isRegistered(userId, eventId)) {
        System.out.println("User already registered — skipping ticket creation");
        return;
    }

    EventRegistration reg = new EventRegistration();
    reg.setUserId(userId);
    reg.setEventId(eventId);

    reg = repo.save(reg); // important for ID
    System.out.println("REG SAVED WITH ID: " + reg.getId());

    Event event = eventService.findById(eventId).orElse(null);
    User user = userService.findById(userId).orElse(null);

    System.out.println("EVENT = " + event);
    System.out.println("USER = " + user);

    String path = ticketService.generateTicket(event, user, reg);
    System.out.println("PATH FROM TICKET SERVICE = " + path);

    reg.setTicketPath(path);
    repo.save(reg);

    System.out.println("UPDATED REG WITH TICKET PATH");
    System.out.println("========== REGISTER END ==========\n");
}



    @Override
    public Long countRegistrations(Long eventId) {
        return repo.countByEventId(eventId);
    }

    @Override
    public List<EventRegistration> getRegistrationsForEvent(Long eventId) {
        return repo.findByEventId(eventId);
    }

    @Override
    public EventRegistration getByUserAndEvent(Long userId, Long eventId) {
        return repo.findByUserIdAndEventId(userId, eventId)
                .orElse(null);  
    }




}
