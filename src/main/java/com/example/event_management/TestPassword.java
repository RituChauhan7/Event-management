package com.example.event_management;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class TestPassword {
    public static void main(String[] args) {
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
     System.out.println(encoder.encode("org@123"));
   // System.out.println(encoder.matches("org123", "$2a$10$Jmj9aKCdnsYfH5ZVbWzJkuUC3LLxUru23oAMghg449FK9jY9iCsRm"));
}


}
//admin-Admin@123 , organizer- org@123 ,