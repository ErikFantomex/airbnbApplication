package com.horacio.projects.airBnbApp.controller;

import com.horacio.projects.airBnbApp.dto.BookingDto;
import com.horacio.projects.airBnbApp.dto.BookingRequest;
import com.horacio.projects.airBnbApp.dto.BookingStatusResponseDto;
import com.horacio.projects.airBnbApp.dto.GuestDto;
import com.horacio.projects.airBnbApp.dto.PaymentResponseDto;
import com.horacio.projects.airBnbApp.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Flujo completo de reservas, huéspedes, pagos y cancelación")
public class HotelBookingController {

    private final BookingService bookingService;

    @PostMapping("/init")
    @Operation(summary = "Iniciar una reserva y apartar inventario")
    public ResponseEntity<BookingDto> initialiseBooking(@Valid @RequestBody BookingRequest bookingRequest) {
        return new ResponseEntity<>(bookingService.initialiseBooking(bookingRequest), HttpStatus.CREATED);
    }

    @PostMapping("/{bookingId}/addGuests")
    @Operation(summary = "Asociar huéspedes a una reserva")
    public ResponseEntity<BookingDto> addGuests(
            @PathVariable Long bookingId,
            @Valid @RequestBody List<@Valid GuestDto> guestDtoList) {
        return ResponseEntity.ok(bookingService.addGuests(bookingId, guestDtoList));
    }

    @PostMapping("/{bookingId}/payments")
    @Operation(summary = "Procesar pago y confirmar reserva")
    public ResponseEntity<PaymentResponseDto> initiatePayment(@PathVariable Long bookingId) {
        return ResponseEntity.ok(bookingService.initiatePayment(bookingId));
    }

    @PostMapping("/{bookingId}/cancel")
    @Operation(summary = "Cancelar reserva y liberar inventario")
    public ResponseEntity<BookingDto> cancelBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(bookingService.cancelBooking(bookingId));
    }

    @GetMapping("/{bookingId}/status")
    @Operation(summary = "Consultar estado actual de una reserva")
    public ResponseEntity<BookingStatusResponseDto> getBookingStatus(@PathVariable Long bookingId) {
        return ResponseEntity.ok(bookingService.getBookingStatus(bookingId));
    }
}
