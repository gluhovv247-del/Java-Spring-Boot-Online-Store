package com.springboot.online_store.repositories;

import com.springboot.online_store.entities.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @Query("""
        SELECT DISTINCT u
        FROM User u
        LEFT JOIN FETCH u.cart c
        WHERE user.email = :email
        """)
    Optional<User> findByEmailWithCart(@Param("email") String email);

    Optional<User> findByEmail(@Param("email") String email);

    boolean existsByEmail(@NotBlank @Email String email);
}
