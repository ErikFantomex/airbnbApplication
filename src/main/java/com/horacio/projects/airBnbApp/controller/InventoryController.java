package com.horacio.projects.airBnbApp.controller;

import com.horacio.projects.airBnbApp.dto.InventoryDto;
import com.horacio.projects.airBnbApp.dto.UpdateInventoryRequestDto;
import com.horacio.projects.airBnbApp.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
@Tag(name = "Admin - Inventory", description = "Consulta y actualización de inventario y tarifas")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/rooms/{roomId}")
    @Operation(summary = "Obtener inventario completo de una habitación")
    public ResponseEntity<List<InventoryDto>> getAllInventoryByRoom(@PathVariable Long roomId) {
        return ResponseEntity.ok(inventoryService.getAllInventoryByRoom(roomId));
    }

    @PatchMapping("/rooms/{roomId}")
    @Operation(summary = "Actualizar surgeFactor o cierre de inventario en un rango de fechas")
    public ResponseEntity<Void> updateInventory(
            @PathVariable Long roomId,
            @Valid @RequestBody UpdateInventoryRequestDto updateInventoryRequestDto) {
        inventoryService.updateInventory(roomId, updateInventoryRequestDto);
        return ResponseEntity.noContent().build();
    }
}
