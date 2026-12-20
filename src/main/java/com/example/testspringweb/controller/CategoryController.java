package com.example.testspringweb.controller;

import com.example.testspringweb.exption.InvalidException;
import com.example.testspringweb.models.Category;
import com.example.testspringweb.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryRepository categoryRepository;

    @GetMapping("/getAll")
    public ResponseEntity<Object> getAll() {
        return new ResponseEntity<>(categoryRepository.findAll(), HttpStatus.OK);
    }

    @PostMapping("/createCategory")
    public ResponseEntity<Object> createCategory(@RequestBody Category category) {
        categoryRepository.save(category);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PostMapping("/updateCategory")
    public ResponseEntity<Object> updateCategory(@RequestBody Category category, @RequestParam Long idCategory) {
        Category existing = categoryRepository.findById(idCategory)
                .orElseThrow(() -> new InvalidException("Không tìm thấy danh mục"));
        existing.setName(category.getName());
        existing.setUpdatedAt(new Date());
        return new ResponseEntity<>(categoryRepository.save(existing), HttpStatus.OK);
    }

    @DeleteMapping("deleteCategory")
    public ResponseEntity<Object> deleteCategory(@RequestParam Long idCategory) {
        categoryRepository.deleteById(idCategory);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
