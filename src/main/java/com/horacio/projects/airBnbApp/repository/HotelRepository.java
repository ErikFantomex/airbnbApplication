package com.horacio.projects.airBnbApp.repository;

import com.horacio.projects.airBnbApp.entity.Hotel;
import com.horacio.projects.airBnbApp.entity.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {
    List<Hotel> findByOwner(User owner);
}
