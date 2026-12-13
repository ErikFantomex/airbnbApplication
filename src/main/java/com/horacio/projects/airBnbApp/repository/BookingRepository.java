package com.horacio.projects.airBnbApp.repository;

import com.horacio.projects.airBnbApp.entity.Booking;
import com.horacio.projects.airBnbApp.entity.Hotel;
import com.horacio.projects.airBnbApp.entity.User;
import com.horacio.projects.airBnbApp.entity.enums.BookingStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByPaymentSessionId(String sessionId);
    List<Booking> findByHotel(Hotel hotel);
    List<Booking> findByHotelAndCreatedAtBetween(Hotel hotel, LocalDateTime startDateTime, LocalDateTime endDateTime);
    List<Booking> findByUserOrderByCreatedAtDesc(User user);
    List<Booking> findByBookingStatusInAndCreatedAtBefore(List<BookingStatus> statuses, LocalDateTime cutoffTime);
    boolean existsByRoomIdAndBookingStatusIn(Long roomId, List<BookingStatus> statuses);
    boolean existsByHotelIdAndBookingStatusIn(Long hotelId, List<BookingStatus> statuses);
}
