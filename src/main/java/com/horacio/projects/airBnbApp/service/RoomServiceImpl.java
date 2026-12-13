package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.dto.RoomDto;
import com.horacio.projects.airBnbApp.entity.Hotel;
import com.horacio.projects.airBnbApp.entity.Room;
import com.horacio.projects.airBnbApp.entity.User;
import com.horacio.projects.airBnbApp.entity.enums.BookingStatus;
import com.horacio.projects.airBnbApp.exception.BadRequestException;
import com.horacio.projects.airBnbApp.exception.ResourceNotFoundException;
import com.horacio.projects.airBnbApp.exception.UnAuthorisedException;
import com.horacio.projects.airBnbApp.repository.BookingRepository;
import com.horacio.projects.airBnbApp.repository.HotelRepository;
import com.horacio.projects.airBnbApp.repository.RoomRepository;
import com.horacio.projects.airBnbApp.util.AppUtils;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;
    private final InventoryService inventoryService;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public RoomDto createNewRoom(Long hotelId, RoomDto roomDto) {
        log.info("Creating a new room in hotel ID: {}", hotelId);
        Hotel hotel = findHotelAndVerifyOwnership(hotelId);
        Room room = modelMapper.map(roomDto, Room.class);
        room.setId(null);
        room.setHotel(hotel);
        room = roomRepository.save(room);

        if (Boolean.TRUE.equals(hotel.getActive())) {
            inventoryService.initializeRoomForAYear(room);
        }
        return modelMapper.map(room, RoomDto.class);
    }

    @Override
    public List<RoomDto> getAllRoomsInHotel(Long hotelId) {
        log.info("Getting all rooms in hotel with ID: {}", hotelId);
        findHotelAndVerifyOwnership(hotelId);
        return roomRepository.findByHotelId(hotelId)
                .stream()
                .map(element -> modelMapper.map(element, RoomDto.class))
                .toList();
    }

    @Override
    public RoomDto getRoomById(Long hotelId, Long roomId) {
        log.info("Getting the room with ID: {} in hotel ID: {}", roomId, hotelId);
        Room room = findRoomAndVerifyHotelAndOwnership(hotelId, roomId);
        return modelMapper.map(room, RoomDto.class);
    }

    @Override
    @Transactional
    public RoomDto updateRoomById(Long hotelId, Long roomId, RoomDto roomDto) {
        log.info("Updating room with ID: {} in hotel ID: {}", roomId, hotelId);
        Room room = findRoomAndVerifyHotelAndOwnership(hotelId, roomId);
        Hotel hotel = room.getHotel();
        modelMapper.map(roomDto, room);
        room.setId(roomId);
        room.setHotel(hotel);
        room = roomRepository.save(room);
        return modelMapper.map(room, RoomDto.class);
    }

    @Transactional
    @Override
    public void deleteRoomById(Long hotelId, Long roomId) {
        log.info("Deleting the room with ID: {} in hotel ID: {}", roomId, hotelId);
        Room room = findRoomAndVerifyHotelAndOwnership(hotelId, roomId);

        boolean hasActiveBookings = bookingRepository.existsByRoomIdAndBookingStatusIn(
                roomId,
                List.of(BookingStatus.RESERVED, BookingStatus.GUESTS_ADDED, BookingStatus.PAYMENT_PENDING, BookingStatus.CONFIRMED)
        );
        if (hasActiveBookings) {
            throw new BadRequestException("Cannot delete room with active bookings");
        }

        inventoryService.deleteAllInventories(room);
        roomRepository.deleteById(roomId);
    }

    private Hotel findHotelAndVerifyOwnership(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));
        User currentUser = AppUtils.getCurrentUser();
        if (hotel.getOwner() != null && !hotel.getOwner().equals(currentUser)) {
            throw new UnAuthorisedException("This user does not own the hotel with ID: " + hotelId);
        }
        return hotel;
    }

    private Room findRoomAndVerifyHotelAndOwnership(Long hotelId, Long roomId) {
        Hotel hotel = findHotelAndVerifyOwnership(hotelId);
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));
        if (!room.getHotel().getId().equals(hotel.getId())) {
            throw new BadRequestException("Room with ID " + roomId + " does not belong to hotel ID " + hotelId);
        }
        return room;
    }
}
