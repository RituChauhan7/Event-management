package com.example.event_management.repository;

import com.example.event_management.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;         
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByRole(String role);   

    List<User> findByRoleNotAndRoleIsNotNull(String role);


}
