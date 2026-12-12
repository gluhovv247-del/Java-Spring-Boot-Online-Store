package com.springboot.online_store.controllers;

import com.springboot.online_store.dtos.cart.CartDto;
import com.springboot.online_store.dtos.cart.CartItemDto;
import com.springboot.online_store.dtos.cart.UpdateCartItemDto;
import com.springboot.online_store.entities.Cart;
import com.springboot.online_store.security.SecurityHelper;
import com.springboot.online_store.services.CartService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/carts")
public class CartController {
    private final CartService cartService;
    private final SecurityHelper securityHelper;

    public CartController(CartService cartService, SecurityHelper securityHelper) {
        this.cartService = cartService;
        this.securityHelper = securityHelper;
    }

    @PostMapping
    public ResponseEntity<CartItemDto> createCartItem(@Valid @RequestBody CartItemDto cartItemDto){
        log.info("create cart item = {}", cartItemDto);
        String email = securityHelper.getCurrentName();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.createCartItem(email, cartItemDto));
    }

    @GetMapping
    public ResponseEntity<CartDto> getCart(){
        log.info("get cart");
        String userEmail = securityHelper.getCurrentName();
        return ResponseEntity.ok(cartService.getCartWithCartItems(userEmail));
    }

    @GetMapping("{id}")
    public ResponseEntity<CartItemDto> getCartItemById(@PathVariable("id") Long id){
        log.info("get cart item by id = {}", id);
        String userEmail = securityHelper.getCurrentName();
        return ResponseEntity.ok(cartService.getCartItemById(userEmail, id));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteCartItem(@PathVariable("id") Long id){
        log.info("delete cart item by id = {}", id);
        String userEmail = securityHelper.getCurrentName();
        cartService.deleteCartItem(userEmail, id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("{id}")
    public ResponseEntity<CartItemDto> updateCartItem(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateCartItemDto cartItemDto
    ){
        log.info("update cart item by id = {}", id);
        String userEmail = securityHelper.getCurrentName();
        return ResponseEntity.ok(cartService.updateCartItem(userEmail, id, cartItemDto));
    }
}
