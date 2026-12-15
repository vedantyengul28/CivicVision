// backend/src/main/java/com/CivicVision/controller/ComplaintCategoryController.java
package com.civicvision.controller;

import com.civicvision.model.ComplaintCategory;
import com.civicvision.repository.ComplaintCategoryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.annotation.PostConstruct;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class ComplaintCategoryController {

    private final ComplaintCategoryRepository categoryRepository;

    public ComplaintCategoryController(ComplaintCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @PostConstruct
    public void seedCategories() {
        String[][] categories = {
            {"Public Works", "Roads, streetlights, and public infrastructure"},
            {"Sanitation", "Garbage collection and street cleaning"},
            {"Water Supply", "Water leaks and supply issues"},
            {"Electricity", "Power outages and electrical hazards"},
            {"Health", "Public health and sanitation concerns"},
            {"Traffic Management", "Traffic signals and road safety"},
            {"Parks and Recreation", "Parks, playgrounds, and public spaces"}
        };
        for (String[] category : categories) {
            if (!categoryRepository.existsByCategoryName(category[0])) {
                ComplaintCategory item = new ComplaintCategory();
                item.setCategoryName(category[0]);
                item.setDescription(category[1]);
                categoryRepository.save(item);
            }
        }
    }

    @GetMapping
    public ResponseEntity<List<ComplaintCategory>> getAllCategories() {
        List<ComplaintCategory> categories = categoryRepository.findAllByOrderByCategoryNameAsc();
        return ResponseEntity.ok(categories);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    // @PreAuthorize("hasRole('ADMIN')") // Comment out or remove this for now
    public ResponseEntity<ComplaintCategory> createCategory(@RequestBody ComplaintCategory category) {
        ComplaintCategory savedCategory = categoryRepository.save(category);
        return new ResponseEntity<>(savedCategory, HttpStatus.CREATED);
    }
}