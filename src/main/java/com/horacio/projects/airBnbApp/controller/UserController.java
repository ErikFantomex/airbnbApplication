package com.horacio.projects.airBnbApp.controller;

import com.horacio.projects.airBnbApp.dto.BookingDto;
import com.horacio.projects.airBnbApp.dto.GuestDto;
import com.horacio.projects.airBnbApp.dto.ProfileUpdateRequestDto;
import com.horacio.projects.airBnbApp.dto.UserDto;
import com.horacio.projects.airBnbApp.service.BookingService;
import com.horacio.projects.airBnbApp.service.GuestService;
import com.horacio.projects.airBnbApp.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Users & Guests", description = "Perfil del usuario, historial de reservas y gestión de huéspedes")
public class UserController {

    private final UserService userService;
    private final BookingService bookingService;
    private final GuestService guestService;

    @GetMapping("/profile")
    @Operation(summary = "Obtener perfil del usuario autenticado")
    public ResponseEntity<UserDto> getMyProfile() {
        return ResponseEntity.ok(userService.getMyProfile());
    }

    @PatchMapping("/profile")
    @Operation(summary = "Actualizar perfil del usuario autenticado")
    public ResponseEntity<UserDto> updateProfile(@Valid @RequestBody ProfileUpdateRequestDto profileUpdateRequestDto) {
        return ResponseEntity.ok(userService.updateProfile(profileUpdateRequestDto));
    }

    @PostMapping("/become-host")
    @Operation(summary = "Habilitar rol HOTEL_MANAGER para administrar hoteles")
    public ResponseEntity<UserDto> becomeHost() {
        return ResponseEntity.ok(userService.becomeHost());
    }

    @GetMapping("/myBookings")
    @Operation(summary = "Listar todas las reservas del usuario autenticado")
    public ResponseEntity<List<BookingDto>> getMyBookings() {
        return ResponseEntity.ok(bookingService.getMyBookings());
    }

    @GetMapping("/guests")
    @Operation(summary = "Listar huéspedes guardados del usuario")
    public ResponseEntity<List<GuestDto>> getAllGuests() {
        return ResponseEntity.ok(guestService.getAllGuests());
    }

    @PostMapping("/guests")
    @Operation(summary = "Agregar un nuevo huésped")
    public ResponseEntity<GuestDto> addNewGuest(@Valid @RequestBody GuestDto guestDto) {
        return new ResponseEntity<>(guestService.addNewGuest(guestDto), HttpStatus.CREATED);
    }

    @PutMapping("/guests/{guestId}")
    @Operation(summary = "Actualizar un huésped por ID")
    public ResponseEntity<GuestDto> updateGuest(
            @PathVariable Long guestId,
            @Valid @RequestBody GuestDto guestDto) {
        return ResponseEntity.ok(guestService.updateGuest(guestId, guestDto));
    }

    @DeleteMapping("/guests/{guestId}")
    @Operation(summary = "Eliminar un huésped por ID")
    public ResponseEntity<Void> deleteGuest(@PathVariable Long guestId) {
        guestService.deleteGuest(guestId);
        return ResponseEntity.noContent().build();
    }
}
