package com.app.repository;

import com.app.model.User;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/*Spring Data JPA implementation of UserRepository, backed by the app_users
  table, plus the extra lookup/exists methods the service layer needs for
  registration and login (by username, by email, or either).*/

@Primary
public interface JpaUserRepository extends JpaRepository<User, Long>, UserRepository {
    boolean existsByUsername(String username);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    Optional<User> findByUsernameOrEmail(String username, String email);
}