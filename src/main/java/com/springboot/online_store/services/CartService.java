package com.springboot.online_store.services;

import com.springboot.online_store.dtos.cart.CartDto;
import com.springboot.online_store.dtos.cart.CartItemDto;
import com.springboot.online_store.dtos.cart.UpdateCartItemDto;
import com.springboot.online_store.entities.CartItem;
import com.springboot.online_store.enums.ProductStatus;
import com.springboot.online_store.exceptions.custom.DiscontinuedProductException;
import com.springboot.online_store.exceptions.custom.InsufficientStockException;
import com.springboot.online_store.mappers.CartItemMapper;
import com.springboot.online_store.mappers.CartMapper;
import com.springboot.online_store.repositories.CartItemRepository;
import com.springboot.online_store.repositories.CartRepository;
import com.springboot.online_store.repositories.ProductRepository;
import com.springboot.online_store.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final CartItemMapper cartItemMapper;
    private final CartMapper cartMapper;

    public CartService(CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       CartRepository cartRepository,
                       CartItemMapper mapper, CartMapper cartMapper
    ) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.cartItemMapper = mapper;
        this.cartMapper = cartMapper;
    }

    @Transactional
    public CartItemDto createCartItem(String email, CartItemDto cartItemDto) {
        var product = productRepository.findWithCategoryById(cartItemDto.productId())
                .orElseThrow(EntityNotFoundException::new);
        var cart = cartRepository.findCartByUserEmail(email)
                .orElseThrow(EntityNotFoundException::new);
        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), product.getId())
                .orElse(null);

        int newQuantity = cartItem != null
                ? cartItem.getQuantity() + cartItemDto.quantity()
                : cartItemDto.quantity();

        if (product.getQuantity() < newQuantity) {
            throw new InsufficientStockException("Not enough products in stock");
        }

        if(!product.isActive()){
            throw new DiscontinuedProductException("Product discontinued now");
        }

        if (cartItem != null) {
            cartItem.setQuantity(cartItem.getQuantity() + cartItemDto.quantity());
        }

        else {
            cartItem = new CartItem(
                    cartItemDto.quantity(),
                    cart,
                    product
            );
        }

        cartItemRepository.save(cartItem);
        return cartItemMapper.toCartItemDto(cartItem);
    }

    public CartDto getCartWithCartItems(String userEmail) {
        var cart = cartRepository.findByUserEmailWithItems(userEmail)
                .orElseThrow(EntityNotFoundException::new);
        return cartMapper.toCartDto(cart);
    }

    public void deleteCartItem(String userEmail, Long id) {
        var cartItem = cartItemRepository.findById(id)
                .orElseThrow(EntityNotFoundException::new);
        checkAccess(userEmail, cartItem);

        cartItemRepository.delete(cartItem);
    }

    @Transactional
    public CartItemDto updateCartItem(String userEmail, Long id, UpdateCartItemDto cartItemDto) {
        var cartItem = cartItemRepository.findById(id)
                .orElseThrow(EntityNotFoundException::new);
        var product = cartItem.getProduct();
        checkAccess(userEmail, cartItem);

        if(product.getQuantity() < cartItemDto.quantity()){
            throw new InsufficientStockException("Not enough products in stock");
        }
        if(product.getStatus() == ProductStatus.DISCONTINUED){
            throw new DiscontinuedProductException("Product is discontinued now");
        }

        cartItem.setQuantity(cartItemDto.quantity());

        return cartItemMapper.toCartItemDto(cartItem);
    }

    public CartItemDto getCartItemById(String userEmail, Long id) {
        var cartItem = cartItemRepository.findById(id)
                .orElseThrow(EntityNotFoundException::new);
        checkAccess(userEmail, cartItem);
        return cartItemMapper.toCartItemDto(cartItem);
    }

    private void checkAccess(String userEmail, CartItem cartItem){
        var cart = cartRepository.findCartByUserEmail(userEmail)
                .orElseThrow(EntityNotFoundException::new);

        if(cart != cartItem.getCart()){
            throw new AccessDeniedException("Access denied to this resource");
        }
    }
}
