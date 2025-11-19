package com.example.event_management;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class TestPassword {
    public static void main(String[] args) {
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
     System.out.println(encoder.encode("1234"));
//    System.out.println(encoder.matches("1234", "$2a$10$d5i4QOk4vVyNQEZmWKp7/ej0RMWIe90qRnvHJEQIXwBeRbLNEWEB."));
}


}
//admin-Admin@123 , organizer- org@123 ,