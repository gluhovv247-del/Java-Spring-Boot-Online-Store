package com.springboot.online_store.dtos.cart;

import lombok.Builder;

import java.util.List;

@Builder
public record CartDto(
        List<CartItemDto> cartItem
) {
}
