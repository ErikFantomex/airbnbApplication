package com.horacio.projects.airBnbApp.controller;

import com.horacio.projects.airBnbApp.dto.HotelInfoDto;
import com.horacio.projects.airBnbApp.dto.HotelPriceDto;
import com.horacio.projects.airBnbApp.dto.HotelSearchRequest;
import com.horacio.projects.airBnbApp.service.HotelService;
import com.horacio.projects.airBnbApp.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
@Tag(name = "Public - Hotels", description = "Búsqueda pública de hoteles disponibles y detalle")
public class HotelBrowseController {

    private final InventoryService inventoryService;
    private final HotelService hotelService;

    @PostMapping("/search")
    @Operation(summary = "Buscar hoteles disponibles (body JSON)")
    public ResponseEntity<Page<HotelPriceDto>> searchHotels(@Valid @RequestBody HotelSearchRequest hotelSearchRequest) {
        return ResponseEntity.ok(inventoryService.searchHotels(hotelSearchRequest));
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar hoteles disponibles (query params)")
    public ResponseEntity<Page<HotelPriceDto>> searchHotelsByParams(
            @RequestParam String city,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer roomsCount,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        HotelSearchRequest request = new HotelSearchRequest();
        request.setCity(city);
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        request.setRoomsCount(roomsCount);
        request.setPage(page);
        request.setSize(size);
        return ResponseEntity.ok(inventoryService.searchHotels(request));
    }

    @GetMapping("/{hotelId}/info")
    @Operation(summary = "Obtener detalle de hotel activo y sus habitaciones")
    public ResponseEntity<HotelInfoDto> getHotelInfo(@PathVariable Long hotelId) {
        return ResponseEntity.ok(hotelService.getHotelInfoById(hotelId));
    }
}
