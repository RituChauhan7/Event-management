package com.example.event_management.service;

import com.example.event_management.model.Category;
import com.example.event_management.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepo;

    public CategoryService(CategoryRepository categoryRepo) {
        this.categoryRepo = categoryRepo;
    }

    public List<Category> findAll() {
        return categoryRepo.findAll();
    }

    public void add(String name) {
        if (categoryRepo.findByName(name) == null) {
            categoryRepo.save(new Category(name));
        }
    }
}
