package com.horacio.projects.airBnbApp.repository;

import com.horacio.projects.airBnbApp.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
