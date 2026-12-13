package com.horacio.projects.airBnbApp.repository;

import com.horacio.projects.airBnbApp.entity.Inventory;
import com.horacio.projects.airBnbApp.entity.Room;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    void deleteByDateAfterAndRoom(LocalDate date, Room room);

    void deleteByRoom(Room room);

    List<Inventory> findByRoomOrderByDateAsc(Room room);

    List<Inventory> findByRoomAndDateBetweenOrderByDateAsc(Room room, LocalDate startDate, LocalDate endDate);

    boolean existsByRoomAndDate(Room room, LocalDate date);

    @Query("""
        SELECT i.hotel.id, AVG(i.price)
        FROM Inventory i
        WHERE LOWER(i.city) = LOWER(:city)
          AND i.date >= :startDate
          AND i.date < :endDate
          AND i.closed = false
          AND i.hotel.active = true
          AND (i.totalCount - i.bookedCount - i.reservedCount) >= :roomsCount
        GROUP BY i.hotel.id
        HAVING COUNT(DISTINCT i.date) = :dateCount
    """)
    Page<Object[]> findHotelsWithAvailableInventory(
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i
        FROM Inventory i
        WHERE i.room = :room
          AND i.date >= :startDate
          AND i.date < :endDate
          AND i.closed = false
          AND (i.totalCount - i.bookedCount - i.reservedCount) >= :roomsCount
        ORDER BY i.date ASC
    """)
    List<Inventory> findAndLockAvailableInventory(
            @Param("room") Room room,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i
        FROM Inventory i
        WHERE i.room = :room
          AND i.date >= :startDate
          AND i.date < :endDate
        ORDER BY i.date ASC
    """)
    List<Inventory> findAndLockInventoryByRoomAndDateRange(
            @Param("room") Room room,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Modifying
    @Query("""
        UPDATE Inventory i
        SET i.reservedCount = i.reservedCount - :numberOfRooms,
            i.bookedCount = i.bookedCount + :numberOfRooms
        WHERE i.room = :room
          AND i.date >= :startDate
          AND i.date < :endDate
          AND i.reservedCount >= :numberOfRooms
    """)
    int confirmBooking(
            @Param("room") Room room,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("numberOfRooms") int numberOfRooms);

    @Modifying
    @Query("""
        UPDATE Inventory i
        SET i.reservedCount = i.reservedCount - :numberOfRooms
        WHERE i.room = :room
          AND i.date >= :startDate
          AND i.date < :endDate
          AND i.reservedCount >= :numberOfRooms
    """)
    int releaseReservedInventory(
            @Param("room") Room room,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("numberOfRooms") int numberOfRooms);

    @Modifying
    @Query("""
        UPDATE Inventory i
        SET i.bookedCount = i.bookedCount - :numberOfRooms
        WHERE i.room = :room
          AND i.date >= :startDate
          AND i.date < :endDate
          AND i.bookedCount >= :numberOfRooms
    """)
    int cancelConfirmedBooking(
            @Param("room") Room room,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("numberOfRooms") int numberOfRooms);

    @Modifying
    @Query("""
        UPDATE Inventory i
        SET i.surgeFactor = COALESCE(:surgeFactor, i.surgeFactor),
            i.closed = COALESCE(:closed, i.closed),
            i.price = i.room.basePrice * COALESCE(:surgeFactor, i.surgeFactor)
        WHERE i.room = :room
          AND i.date BETWEEN :startDate AND :endDate
    """)
    void updateInventory(
            @Param("room") Room room,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("closed") Boolean closed,
            @Param("surgeFactor") BigDecimal surgeFactor);

    List<Inventory> findByDateBetween(LocalDate startDate, LocalDate endDate);
}
