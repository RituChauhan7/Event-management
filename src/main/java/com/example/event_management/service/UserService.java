package com.example.event_management.service;

import com.example.event_management.model.User;
import java.util.List;
import java.util.Optional;

public interface UserService {
    User findByEmail(String email);
    // User findById(Long id);
    Optional<User> findById(Long id);
    List<User> findAll();
    void deleteUser(Long id);
    User save(User user);
    User updateRole(Long id, String newRole);
    List<User> getOrganizers();   
    List<User> getNonAdminUsers();
    List<User> getOnlyUsers();
    


}
