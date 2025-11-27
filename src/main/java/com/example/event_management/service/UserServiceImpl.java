package com.example.event_management.service;

import com.example.event_management.model.User;
import com.example.event_management.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
    }


    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public User updateRole(Long id, String newRole) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole(newRole);
        return userRepository.save(user);
    }

    @Override
    public List<User> getOrganizers() {
        return userRepository.findByRole("ROLE_ORGANIZER");
    }

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> getNonAdminUsers() {
        return userRepository.findByRoleNotAndRoleIsNotNull("ROLE_ADMIN");
    }

    @Override
    public List<User> getOnlyUsers() {
        return userRepository.findByRole("ROLE_USER");
    }


}
