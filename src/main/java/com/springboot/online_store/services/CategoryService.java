package com.springboot.online_store.services;

import com.springboot.online_store.constants.BusinessConstants;
import com.springboot.online_store.dtos.category.CategoryCreateDto;
import com.springboot.online_store.dtos.category.CategoryInfoDto;
import com.springboot.online_store.entities.Category;
import com.springboot.online_store.exceptions.custom.CategoryNotEmptyException;
import com.springboot.online_store.mappers.CategoryMapper;
import com.springboot.online_store.repositories.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper mapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper mapper) {
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
    }

    public CategoryInfoDto createCategory(CategoryCreateDto categoryDto) {
        log.debug("Creating category with name {}", categoryDto.name());
        Category parentCategory = null;

        if(categoryDto.parentId() != null) {
            parentCategory = categoryRepository.findWithoutProductById(categoryDto.parentId())
                    .orElseThrow(EntityNotFoundException::new);
        }

        Category category = new Category(categoryDto.name(), parentCategory);
        var savedCategory = categoryRepository.save(category);

        log.debug("Category with id {} successfully created with parentId {}",
                category.getId(), categoryDto.parentId());

        return mapper.toCategoryInfo(savedCategory);
    }

    public List<CategoryInfoDto> getCategories(Integer pageSize, Integer pageNumber) {
        log.debug("Retrieving categories on the page {} with size {}", pageNumber, pageSize);
        if(pageSize == null || pageSize <= 0){
            pageSize = BusinessConstants.DEFAULT_PAGE_SIZE;
        }
        if(pageNumber == null || pageNumber < 0 || pageNumber > BusinessConstants.DEFAULT_PAGE_NUMBER){
            pageNumber = BusinessConstants.DEFAULT_PAGE_NUMBER;
        }

        Pageable pageable = Pageable.ofSize(pageSize).withPage(pageNumber);
        var categories = categoryRepository.findAll(pageable)
                .stream().toList();

        log.debug("Retrieved {} categories", categories.size());

        return mapper.toCategoryInfoDtoList(categories);
    }

    @Transactional
    public CategoryInfoDto updateCategory(CategoryCreateDto createDto, Long id) {
        log.debug("Updating category with id {}", id);
        var category = categoryRepository.findById(id).orElseThrow(EntityNotFoundException::new);

        if(createDto.parentId() != null) {
            var parentCategory = categoryRepository.findById(createDto.parentId()).orElseThrow(EntityNotFoundException::new);
            category.setParent(parentCategory);
        }

        category.setName(createDto.name());

        log.debug("Category with id {} successfully updated", id);

        return mapper.toCategoryInfo(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        log.debug("Deleting category with id {}", id);

        var category = categoryRepository.findWithProductById(id)
                .orElseThrow(EntityNotFoundException::new);

        if (!category.getProducts().isEmpty()) {
            log.debug("Can't delete category with products");
            throw new CategoryNotEmptyException(
                    "Category contains products"
            );
        }

        if (!category.getChildren().isEmpty()) {
            log.debug("Can't delete category with subcategories");
            throw new CategoryNotEmptyException(
                    "Category contains subcategories"
            );
        }
        categoryRepository.delete(category);
        log.debug("Category {} successfully deleted", id);
    }

    public CategoryInfoDto getCategory(Long id) {
        log.debug("Retrieving category with id {}", id);
        var category = categoryRepository.findWithoutProductById(id)
                .orElseThrow(EntityNotFoundException::new);
        return mapper.toCategoryInfo(category);
    }
}
