package com.springboot.online_store.repositories;

import com.springboot.online_store.entities.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findCartByUserEmail(String email);
    @Query("""
        SELECT DISTINCT c
        FROM Cart c
        LEFT JOIN FETCH c.cartItem ci
        LEFT JOIN FETCH ci.product p
        WHERE c.user.email = :email
        """)
    Optional<Cart> findByUserEmailWithItems(@Param("email") String email);
}
