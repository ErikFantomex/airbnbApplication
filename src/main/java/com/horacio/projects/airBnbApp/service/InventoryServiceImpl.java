package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.dto.HotelDto;
import com.horacio.projects.airBnbApp.dto.HotelPriceDto;
import com.horacio.projects.airBnbApp.dto.HotelSearchRequest;
import com.horacio.projects.airBnbApp.dto.InventoryDto;
import com.horacio.projects.airBnbApp.dto.UpdateInventoryRequestDto;
import com.horacio.projects.airBnbApp.entity.Hotel;
import com.horacio.projects.airBnbApp.entity.Inventory;
import com.horacio.projects.airBnbApp.entity.Room;
import com.horacio.projects.airBnbApp.entity.User;
import com.horacio.projects.airBnbApp.exception.BadRequestException;
import com.horacio.projects.airBnbApp.exception.ResourceNotFoundException;
import com.horacio.projects.airBnbApp.exception.UnAuthorisedException;
import com.horacio.projects.airBnbApp.repository.HotelRepository;
import com.horacio.projects.airBnbApp.repository.InventoryRepository;
import com.horacio.projects.airBnbApp.repository.RoomRepository;
import com.horacio.projects.airBnbApp.util.AppUtils;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public void initializeRoomForAYear(Room room) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusYears(1);

        Set<LocalDate> existingDates = inventoryRepository
                .findByRoomAndDateBetweenOrderByDateAsc(room, today, endDate)
                .stream()
                .map(Inventory::getDate)
                .collect(Collectors.toSet());

        List<Inventory> inventoriesToSave = new ArrayList<>();
        for (LocalDate date = today; !date.isAfter(endDate); date = date.plusDays(1)) {
            if (!existingDates.contains(date)) {
                Inventory inventory = Inventory.builder()
                        .hotel(room.getHotel())
                        .room(room)
                        .bookedCount(0)
                        .reservedCount(0)
                        .city(room.getHotel().getCity())
                        .date(date)
                        .price(room.getBasePrice())
                        .surgeFactor(BigDecimal.ONE)
                        .totalCount(room.getTotalCount())
                        .closed(false)
                        .build();
                inventoriesToSave.add(inventory);
            }
        }
        if (!inventoriesToSave.isEmpty()) {
            inventoryRepository.saveAll(inventoriesToSave);
        }
    }

    @Override
    @Transactional
    public void deleteFutureInventories(Room room) {
        LocalDate today = LocalDate.now();
        inventoryRepository.deleteByDateAfterAndRoom(today, room);
    }

    @Override
    @Transactional
    public void deleteAllInventories(Room room) {
        inventoryRepository.deleteByRoom(room);
    }

    @Override
    public Page<HotelPriceDto> searchHotels(HotelSearchRequest hotelSearchRequest) {
        LocalDate startDate = hotelSearchRequest.getStartDate();
        LocalDate endDate = hotelSearchRequest.getEndDate();
        if (!endDate.isAfter(startDate)) {
            throw new BadRequestException("End date must be after start date");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new BadRequestException("Start date cannot be in the past");
        }

        long dateCount = ChronoUnit.DAYS.between(startDate, endDate);
        Pageable pageable = PageRequest.of(
                hotelSearchRequest.getPage() != null ? hotelSearchRequest.getPage() : 0,
                hotelSearchRequest.getSize() != null ? hotelSearchRequest.getSize() : 10
        );

        Page<Object[]> results = inventoryRepository.findHotelsWithAvailableInventory(
                hotelSearchRequest.getCity(),
                startDate,
                endDate,
                hotelSearchRequest.getRoomsCount(),
                dateCount,
                pageable
        );

        List<Long> hotelIds = results.getContent().stream()
                .map(row -> (Long) row[0])
                .toList();

        Map<Long, Hotel> hotelsById = hotelRepository.findAllById(hotelIds).stream()
                .collect(Collectors.toMap(Hotel::getId, Function.identity()));

        return results.map(row -> {
            Long hotelId = (Long) row[0];
            Double avgPrice = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;
            Hotel hotel = hotelsById.get(hotelId);
            HotelDto hotelDto = modelMapper.map(hotel, HotelDto.class);
            return new HotelPriceDto(hotelDto, BigDecimal.valueOf(avgPrice));
        });
    }

    @Override
    public List<InventoryDto> getAllInventoryByRoom(Long roomId) {
        Room room = findRoomAndVerifyOwnership(roomId);
        return inventoryRepository.findByRoomOrderByDateAsc(room)
                .stream()
                .map(inventory -> modelMapper.map(inventory, InventoryDto.class))
                .toList();
    }

    @Override
    @Transactional
    public void updateInventory(Long roomId, UpdateInventoryRequestDto requestDto) {
        Room room = findRoomAndVerifyOwnership(roomId);
        if (requestDto.getEndDate().isBefore(requestDto.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        List<Inventory> inventories = inventoryRepository.findAndLockInventoryByRoomAndDateRange(
                room,
                requestDto.getStartDate(),
                requestDto.getEndDate().plusDays(1)
        );

        for (Inventory inventory : inventories) {
            if (requestDto.getSurgeFactor() != null) {
                inventory.setSurgeFactor(requestDto.getSurgeFactor());
                inventory.setPrice(room.getBasePrice().multiply(requestDto.getSurgeFactor()));
            }
            if (requestDto.getClosed() != null) {
                inventory.setClosed(requestDto.getClosed());
            }
        }
        inventoryRepository.saveAll(inventories);
    }

    private Room findRoomAndVerifyOwnership(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));
        User currentUser = AppUtils.getCurrentUser();
        if (room.getHotel().getOwner() != null && !room.getHotel().getOwner().equals(currentUser)) {
            throw new UnAuthorisedException("You are not allowed to manage inventory for room ID: " + roomId);
        }
        return room;
    }
}
