package com.springboot.online_store.mappers;

import com.springboot.online_store.dtos.cart.CartDto;
import com.springboot.online_store.entities.Cart;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
uses = CartItemMapper.class
)
public interface CartMapper {
    CartDto toCartDto(Cart cart);
}

