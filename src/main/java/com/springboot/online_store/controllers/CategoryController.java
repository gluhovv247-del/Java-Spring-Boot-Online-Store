package com.springboot.online_store.controllers;

import com.springboot.online_store.dtos.category.CategoryCreateDto;
import com.springboot.online_store.dtos.category.CategoryInfoDto;
import com.springboot.online_store.services.CategoryService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @PostMapping
    public ResponseEntity<CategoryInfoDto> createCategory(@Valid @RequestBody CategoryCreateDto categoryDto){
        log.info("create category: {}", categoryDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryService.createCategory(categoryDto));
    }

    @GetMapping("{id}")
    public ResponseEntity<CategoryInfoDto> getCategory(
            @PathVariable("id") Long id
    ){
        log.info("get category with id = {}", id);
        return ResponseEntity.ok(categoryService.getCategory(id));
    }

    @GetMapping
    public ResponseEntity<List<CategoryInfoDto>> getCategories(
            @RequestParam(name = "pageSize", required = false) Integer pageSize,
            @RequestParam(name = "pageNumber", required = false) Integer pageNumber
    ){
        log.info("get all categories");
        return ResponseEntity.ok(categoryService.getCategories(pageSize, pageNumber));
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CategoryInfoDto> updateCategory(@Valid @RequestBody CategoryCreateDto createDto, @PathVariable Long id){
        log.info("update category with id = {}", id);
        return ResponseEntity.ok(categoryService.updateCategory(createDto, id));
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmptyCategory(@PathVariable("id") Long id){
        log.info("delete only empty category with id = {}", id);
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
