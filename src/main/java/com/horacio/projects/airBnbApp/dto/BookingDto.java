package com.horacio.projects.airBnbApp.dto;

import com.horacio.projects.airBnbApp.entity.enums.BookingStatus;
import com.horacio.projects.airBnbApp.entity.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import lombok.Data;

@Data
public class BookingDto {
    private Long id;
    private Long hotelId;
    private Long roomId;
    private Long userId;
    private Integer roomsCount;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private BookingStatus bookingStatus;
    private Set<GuestDto> guests;
    private BigDecimal amount;
    private PaymentStatus paymentStatus;
    private String transactionId;
}
