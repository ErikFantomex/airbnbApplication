package com.horacio.projects.airBnbApp.repository;

import com.horacio.projects.airBnbApp.entity.Guest;
import com.horacio.projects.airBnbApp.entity.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestRepository extends JpaRepository<Guest, Long> {
    List<Guest> findByUser(User user);
}
