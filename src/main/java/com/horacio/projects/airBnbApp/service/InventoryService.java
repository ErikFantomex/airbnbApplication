package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.dto.HotelPriceDto;
import com.horacio.projects.airBnbApp.dto.HotelSearchRequest;
import com.horacio.projects.airBnbApp.dto.InventoryDto;
import com.horacio.projects.airBnbApp.dto.UpdateInventoryRequestDto;
import com.horacio.projects.airBnbApp.entity.Room;
import java.util.List;
import org.springframework.data.domain.Page;

public interface InventoryService {
    void initializeRoomForAYear(Room room);
    void deleteFutureInventories(Room room);
    void deleteAllInventories(Room room);
    Page<HotelPriceDto> searchHotels(HotelSearchRequest hotelSearchRequest);
    List<InventoryDto> getAllInventoryByRoom(Long roomId);
    void updateInventory(Long roomId, UpdateInventoryRequestDto updateInventoryRequestDto);
}
