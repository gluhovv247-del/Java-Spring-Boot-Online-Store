package com.springboot.online_store.services;

import com.springboot.online_store.constants.BusinessConstants;
import com.springboot.online_store.dtos.product.*;
import com.springboot.online_store.entities.Category;
import com.springboot.online_store.entities.Product;
import com.springboot.online_store.enums.ProductStatus;
import com.springboot.online_store.mappers.ProductMapper;
import com.springboot.online_store.repositories.CategoryRepository;
import com.springboot.online_store.repositories.ProductRepository;
import com.springboot.online_store.sorting.ProductSort;
import com.springboot.online_store.specifications.ProductSpecification;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper mapper;
    private final ProductSort sort;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository, ProductMapper mapper, ProductSort sort) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
        this.sort = sort;
    }

    public ProductInfoDto getProduct(Long id) {
        log.debug("Getting product with id {}", id);
        var product = productRepository.findWithCategoryById(id).orElseThrow(EntityNotFoundException::new);
        return mapper.toProductInfoDto(product);
    }

    public ProductInfoDto createProduct(CreateAndUpdateProductDto productDto) {
        log.debug("Creating product with name {}", productDto.name());
        Category category = categoryRepository.findById(productDto.categoryId())
                .orElseThrow(EntityNotFoundException::new);
        ProductStatus status;

        if(productDto.quantity() == 0){
            log.debug("product has discontinued status");
            status = ProductStatus.DISCONTINUED;
        }
        else{
            status = productDto.status();
        }

        var product = new Product(
                productDto.name(),
                productDto.price(),
                productDto.quantity(),
                productDto.imageUrl(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                category,
                status
        );

        product = productRepository.save(product);

        log.debug("Product successfully created with id {}", product.getId());
        return mapper.toProductInfoDto(product);
    }

    public void deleteProduct(Long id) {
        log.debug("Deleting product with id {}", id);
        var product = productRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        productRepository.delete(product);
        log.debug("Product with id {} successfully deleted", id);
    }

    @Transactional
    public ProductInfoDto updateProduct(Long id, CreateAndUpdateProductDto productDto) {
        log.debug("Updating product with id {}", id);

        var product = productRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        var category = categoryRepository.findById(productDto.categoryId())
                .orElseThrow(EntityNotFoundException::new);

        product.setName(productDto.name());
        product.setPrice(productDto.price());
        product.setQuantity(productDto.quantity());
        product.setImageUrl(productDto.imageUrl());
        product.setCategory(category);
        product.setUpdatedTime(LocalDateTime.now());

        if (productDto.quantity() == 0) {
            log.debug("product has discontinued status after updating");
            product.setStatus(ProductStatus.DISCONTINUED);
        } else {
            product.setStatus(productDto.status());
        }

        log.debug("product with id {} successfully updated", product.getId());

        return mapper.toProductInfoDto(product);
    }

    public List<ProductInfoDto> getCatalog(ProductFilter filter) {
        log.debug("Retrieving catalog of products on page {} with size {}",
                filter.pageNumber(), filter.pageSize());

        Specification<Product> specification = Specification.unrestricted();
        specification = specification.and(ProductSpecification.isAvailable());

        if (filter.category() != null) {
            specification =
                    specification.and(ProductSpecification.hasCategory(filter.category()));
        }

        int pageNumber = filter.pageNumber() != null
                ? filter.pageNumber() : BusinessConstants.DEFAULT_PAGE_NUMBER;

        int pageSize = filter.pageSize() != null
                && filter.pageSize() < BusinessConstants.DEFAULT_PAGE_SIZE
                ? filter.pageSize() : BusinessConstants.DEFAULT_PAGE_SIZE;

        var pageable = Pageable.ofSize(pageSize).withPage(pageNumber);
        var products = productRepository.findAll(specification, pageable).toList();

        log.debug("received: {} products in catalog", products.size());

        return mapper.toProductInfoDtoList(products);
    }

    public List<ProductInfoDto> searchByFilter(ProductSearchFilter searchFilter){
        log.debug("searching products with params {}", searchFilter);

        Specification<Product> specification = Specification.unrestricted();
        specification = specification.and(ProductSpecification.isAvailable());

        int pageNumber = searchFilter.pageNumber() != null ?
                searchFilter.pageNumber() : BusinessConstants.DEFAULT_PAGE_NUMBER;

        int pageSize = searchFilter.pageSize() != null ?
                searchFilter.pageSize() : BusinessConstants.DEFAULT_PAGE_SIZE;

        var pageable = PageRequest.of(
                pageNumber,
                pageSize,
                sort.getSort(searchFilter.sortType())
        );

        specification = fillSpecification(specification, searchFilter);
        var products = productRepository.findAll(specification, pageable).toList();

        log.debug("received: {} products", products.size());

        return mapper.toProductInfoDtoList(products);
    }

    private Specification<Product> fillSpecification(Specification<Product> spec,
                                                     ProductSearchFilter filter){
        log.debug("filling specification with parameters");
        if(filter.name() != null){
            spec = spec.and(ProductSpecification.hasName(filter.name()));
        }
        if(filter.category() != null){
            spec = spec.and(ProductSpecification.hasCategory(filter.category()));
        }
        if(filter.minPrice() != null && filter.maxPrice() != null){
            spec = spec.and(ProductSpecification.priceBetween(filter.minPrice(), filter.maxPrice()));
        }
        log.debug("specification successfully filled");
        return spec;
    }
}
