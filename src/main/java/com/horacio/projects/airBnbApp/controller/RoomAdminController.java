package com.horacio.projects.airBnbApp.controller;

import com.horacio.projects.airBnbApp.dto.RoomDto;
import com.horacio.projects.airBnbApp.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/hotels/{hotelId}/rooms")
@RequiredArgsConstructor
@Tag(name = "Admin - Rooms", description = "Gestión administrativa de habitaciones por hotel")
public class RoomAdminController {

    private final RoomService roomService;

    @PostMapping
    @Operation(summary = "Crear nueva habitación en un hotel")
    public ResponseEntity<RoomDto> createNewRoom(
            @PathVariable Long hotelId,
            @Valid @RequestBody RoomDto roomDto) {
        RoomDto room = roomService.createNewRoom(hotelId, roomDto);
        return new ResponseEntity<>(room, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Listar habitaciones de un hotel")
    public ResponseEntity<List<RoomDto>> getAllRoomsInHotel(@PathVariable Long hotelId) {
        return ResponseEntity.ok(roomService.getAllRoomsInHotel(hotelId));
    }

    @GetMapping("/{roomId}")
    @Operation(summary = "Obtener habitación por ID")
    public ResponseEntity<RoomDto> getRoomById(@PathVariable Long hotelId, @PathVariable Long roomId) {
        return ResponseEntity.ok(roomService.getRoomById(hotelId, roomId));
    }

    @PutMapping("/{roomId}")
    @Operation(summary = "Actualizar habitación por ID")
    public ResponseEntity<RoomDto> updateRoomById(
            @PathVariable Long hotelId,
            @PathVariable Long roomId,
            @Valid @RequestBody RoomDto roomDto) {
        return ResponseEntity.ok(roomService.updateRoomById(hotelId, roomId, roomDto));
    }

    @DeleteMapping("/{roomId}")
    @Operation(summary = "Eliminar habitación por ID")
    public ResponseEntity<Void> deleteRoomById(@PathVariable Long hotelId, @PathVariable Long roomId) {
        roomService.deleteRoomById(hotelId, roomId);
        return ResponseEntity.noContent().build();
    }
}
