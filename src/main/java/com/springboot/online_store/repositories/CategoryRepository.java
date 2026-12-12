package com.springboot.online_store.repositories;

import com.springboot.online_store.entities.Category;
import com.springboot.online_store.entities.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    @EntityGraph(attributePaths = {"products", "parent"})
    Optional<Category> findWithProductById(Long id);

    @EntityGraph(attributePaths = {"parent"})
    Optional<Category> findWithoutProductById(Long id);

}
