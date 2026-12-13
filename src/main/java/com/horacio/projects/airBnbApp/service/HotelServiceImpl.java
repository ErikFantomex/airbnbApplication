package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.dto.HotelDto;
import com.horacio.projects.airBnbApp.dto.HotelInfoDto;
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
@Slf4j
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final ModelMapper modelMapper;
    private final InventoryService inventoryService;

    @Override
    public HotelDto createNewHotel(HotelDto hotelDto) {
        log.info("Creating a new hotel with name: {}", hotelDto.getName());
        Hotel hotel = modelMapper.map(hotelDto, Hotel.class);
        hotel.setId(null);
        hotel.setActive(false);
        hotel.setOwner(AppUtils.getCurrentUser());
        hotel = hotelRepository.save(hotel);
        log.info("Created a new hotel with ID: {}", hotel.getId());
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    public HotelDto getHotelById(Long id) {
        log.info("Getting hotel with ID: {}", id);
        Hotel hotel = findHotelAndVerifyOwnership(id);
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    public List<HotelDto> getAllHotels() {
        User user = AppUtils.getCurrentUser();
        log.info("Getting all hotels for user ID: {}", user.getId());
        return hotelRepository.findByOwner(user)
                .stream()
                .map(hotel -> modelMapper.map(hotel, HotelDto.class))
                .toList();
    }

    @Override
    public HotelDto updateHotelById(Long id, HotelDto hotelDto) {
        log.info("Updating hotel with ID: {}", id);
        Hotel hotel = findHotelAndVerifyOwnership(id);
        User owner = hotel.getOwner();
        Boolean active = hotel.getActive();
        modelMapper.map(hotelDto, hotel);
        hotel.setId(id);
        hotel.setOwner(owner);
        hotel.setActive(active);
        hotel = hotelRepository.save(hotel);
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    @Transactional
    public void deleteHotelById(Long id) {
        log.info("Deleting hotel with ID: {}", id);
        Hotel hotel = findHotelAndVerifyOwnership(id);

        boolean hasActiveBookings = bookingRepository.existsByHotelIdAndBookingStatusIn(
                id,
                List.of(BookingStatus.RESERVED, BookingStatus.GUESTS_ADDED, BookingStatus.PAYMENT_PENDING, BookingStatus.CONFIRMED)
        );
        if (hasActiveBookings) {
            throw new BadRequestException("Cannot delete hotel with active bookings");
        }

        List<Room> rooms = roomRepository.findByHotelId(id);
        for (Room room : rooms) {
            inventoryService.deleteAllInventories(room);
            roomRepository.delete(room);
        }
        hotelRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void activateHotel(Long hotelId) {
        log.info("Activating hotel with ID: {}", hotelId);
        Hotel hotel = findHotelAndVerifyOwnership(hotelId);
        hotel.setActive(true);
        hotelRepository.save(hotel);

        List<Room> rooms = roomRepository.findByHotelId(hotelId);
        for (Room room : rooms) {
            inventoryService.initializeRoomForAYear(room);
        }
    }

    @Override
    public HotelInfoDto getHotelInfoById(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        if (!Boolean.TRUE.equals(hotel.getActive())) {
            throw new ResourceNotFoundException("Hotel is not active with ID: " + hotelId);
        }

        List<RoomDto> rooms = roomRepository.findByHotelId(hotelId)
                .stream()
                .map(room -> modelMapper.map(room, RoomDto.class))
                .toList();

        return new HotelInfoDto(modelMapper.map(hotel, HotelDto.class), rooms);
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
}
