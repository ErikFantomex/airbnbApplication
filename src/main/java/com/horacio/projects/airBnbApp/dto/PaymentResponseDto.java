package com.horacio.projects.airBnbApp.dto;

import com.horacio.projects.airBnbApp.entity.enums.BookingStatus;
import com.horacio.projects.airBnbApp.entity.enums.PaymentStatus;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponseDto {
    private Long bookingId;
    private String transactionId;
    private PaymentStatus paymentStatus;
    private BookingStatus bookingStatus;
    private BigDecimal amount;
}
