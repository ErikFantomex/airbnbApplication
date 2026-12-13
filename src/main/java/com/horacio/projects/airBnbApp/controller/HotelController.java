package com.horacio.projects.airBnbApp.controller;

import com.horacio.projects.airBnbApp.dto.BookingDto;
import com.horacio.projects.airBnbApp.dto.HotelDto;
import com.horacio.projects.airBnbApp.dto.HotelReportDto;
import com.horacio.projects.airBnbApp.service.BookingService;
import com.horacio.projects.airBnbApp.service.HotelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/hotels")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin - Hotels", description = "Gestión administrativa de hoteles, reservas y reportes")
public class HotelController {

    private final HotelService hotelService;
    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "Crear un nuevo hotel")
    public ResponseEntity<HotelDto> createNewHotel(@Valid @RequestBody HotelDto hotelDto) {
        log.info("Attempting to create a new hotel with name: {}", hotelDto.getName());
        HotelDto hotel = hotelService.createNewHotel(hotelDto);
        return new ResponseEntity<>(hotel, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Listar hoteles del propietario autenticado")
    public ResponseEntity<List<HotelDto>> getAllHotels() {
        return ResponseEntity.ok(hotelService.getAllHotels());
    }

    @GetMapping("/{hotelId}")
    @Operation(summary = "Obtener hotel por ID")
    public ResponseEntity<HotelDto> getHotelById(@PathVariable Long hotelId) {
        HotelDto hotelDto = hotelService.getHotelById(hotelId);
        return ResponseEntity.ok(hotelDto);
    }

    @PutMapping("/{hotelId}")
    @Operation(summary = "Actualizar hotel por ID")
    public ResponseEntity<HotelDto> updateHotelById(
            @PathVariable Long hotelId,
            @Valid @RequestBody HotelDto hotelDto) {
        HotelDto hotel = hotelService.updateHotelById(hotelId, hotelDto);
        return ResponseEntity.ok(hotel);
    }

    @DeleteMapping("/{hotelId}")
    @Operation(summary = "Eliminar hotel por ID")
    public ResponseEntity<Void> deleteHotelById(@PathVariable Long hotelId) {
        hotelService.deleteHotelById(hotelId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{hotelId}/activate")
    @Operation(summary = "Activar hotel e inicializar inventario de 1 año")
    public ResponseEntity<Void> activateHotel(@PathVariable Long hotelId) {
        hotelService.activateHotel(hotelId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{hotelId}")
    @Operation(summary = "Activar hotel por PATCH (compatibilidad)")
    public ResponseEntity<Void> activeHotel(@PathVariable Long hotelId) {
        hotelService.activateHotel(hotelId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{hotelId}/bookings")
    @Operation(summary = "Listar todas las reservas de un hotel")
    public ResponseEntity<List<BookingDto>> getAllBookingsByHotelId(@PathVariable Long hotelId) {
        return ResponseEntity.ok(bookingService.getAllBookingsByHotelId(hotelId));
    }

    @GetMapping("/{hotelId}/reports")
    @Operation(summary = "Obtener reporte de ingresos y reservas de un hotel")
    public ResponseEntity<HotelReportDto> getHotelReport(
            @PathVariable Long hotelId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        LocalDate resolvedStart = startDate != null ? startDate : LocalDate.now().minusMonths(1);
        LocalDate resolvedEnd = endDate != null ? endDate : LocalDate.now();
        return ResponseEntity.ok(bookingService.getHotelReport(hotelId, resolvedStart, resolvedEnd));
    }
}
