package com.example.event_management;

import com.example.event_management.service.CategoryService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class EventManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventManagementApplication.class, args);
    }

    //Insert Default if other do not exist
    @Bean
    CommandLineRunner loadCategories(CategoryService categoryService) {
        return args -> {
            categoryService.add("Music");
            categoryService.add("Art");
            categoryService.add("Tech");
            categoryService.add("Sports");
            categoryService.add("Education");
            categoryService.add("Workshop");
            categoryService.add("Festival");
        };
    }
}


