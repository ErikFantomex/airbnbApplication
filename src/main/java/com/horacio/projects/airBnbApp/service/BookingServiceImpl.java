package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.dto.BookingDto;
import com.horacio.projects.airBnbApp.dto.BookingRequest;
import com.horacio.projects.airBnbApp.dto.BookingStatusResponseDto;
import com.horacio.projects.airBnbApp.dto.GuestDto;
import com.horacio.projects.airBnbApp.dto.HotelReportDto;
import com.horacio.projects.airBnbApp.dto.PaymentResponseDto;
import com.horacio.projects.airBnbApp.entity.Booking;
import com.horacio.projects.airBnbApp.entity.Guest;
import com.horacio.projects.airBnbApp.entity.Hotel;
import com.horacio.projects.airBnbApp.entity.Inventory;
import com.horacio.projects.airBnbApp.entity.Payment;
import com.horacio.projects.airBnbApp.entity.Room;
import com.horacio.projects.airBnbApp.entity.User;
import com.horacio.projects.airBnbApp.entity.enums.BookingStatus;
import com.horacio.projects.airBnbApp.entity.enums.PaymentStatus;
import com.horacio.projects.airBnbApp.exception.BadRequestException;
import com.horacio.projects.airBnbApp.exception.ResourceNotFoundException;
import com.horacio.projects.airBnbApp.exception.UnAuthorisedException;
import com.horacio.projects.airBnbApp.repository.BookingRepository;
import com.horacio.projects.airBnbApp.repository.GuestRepository;
import com.horacio.projects.airBnbApp.repository.HotelRepository;
import com.horacio.projects.airBnbApp.repository.InventoryRepository;
import com.horacio.projects.airBnbApp.repository.PaymentRepository;
import com.horacio.projects.airBnbApp.repository.RoomRepository;
import com.horacio.projects.airBnbApp.strategy.PricingService;
import com.horacio.projects.airBnbApp.util.AppUtils;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final InventoryRepository inventoryRepository;
    private final GuestRepository guestRepository;
    private final PaymentRepository paymentRepository;
    private final PricingService pricingService;
    private final ModelMapper modelMapper;

    @Value("${booking.expiration.minutes:15}")
    private long bookingExpirationMinutes;

    @Override
    @Transactional
    public BookingDto initialiseBooking(BookingRequest bookingRequest) {
        LocalDate checkIn = bookingRequest.getCheckInDate();
        LocalDate checkOut = bookingRequest.getCheckOutDate();

        if (!checkOut.isAfter(checkIn)) {
            throw new BadRequestException("Check-out date must be after check-in date");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new BadRequestException("Check-in date cannot be in the past");
        }

        Hotel hotel = hotelRepository.findById(bookingRequest.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + bookingRequest.getHotelId()));

        if (!Boolean.TRUE.equals(hotel.getActive())) {
            throw new BadRequestException("Hotel is not currently active");
        }

        Room room = roomRepository.findById(bookingRequest.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + bookingRequest.getRoomId()));

        if (!room.getHotel().getId().equals(hotel.getId())) {
            throw new BadRequestException("Room does not belong to the specified hotel");
        }

        long daysCount = ChronoUnit.DAYS.between(checkIn, checkOut);
        List<Inventory> inventoryList = inventoryRepository.findAndLockAvailableInventory(
                room, checkIn, checkOut, bookingRequest.getRoomsCount()
        );

        if (inventoryList.size() != daysCount) {
            throw new IllegalStateException("Room is not available for the selected dates");
        }

        for (Inventory inventory : inventoryList) {
            inventory.setReservedCount(inventory.getReservedCount() + bookingRequest.getRoomsCount());
        }
        inventoryRepository.saveAll(inventoryList);

        BigDecimal totalPrice = pricingService.calculateTotalPrice(inventoryList)
                .multiply(BigDecimal.valueOf(bookingRequest.getRoomsCount()))
                .setScale(2, RoundingMode.HALF_UP);

        Booking booking = Booking.builder()
                .hotel(hotel)
                .room(room)
                .user(AppUtils.getCurrentUser())
                .roomsCount(bookingRequest.getRoomsCount())
                .checkInDate(checkIn)
                .checkOutDate(checkOut)
                .bookingStatus(BookingStatus.RESERVED)
                .amount(totalPrice)
                .guests(new HashSet<>())
                .build();

        booking = bookingRepository.save(booking);
        log.info("Initialized booking ID: {} for user ID: {}", booking.getId(), booking.getUser().getId());
        return toBookingDto(booking);
    }

    @Override
    @Transactional
    public BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList) {
        if (guestDtoList == null || guestDtoList.isEmpty()) {
            throw new BadRequestException("At least one guest is required");
        }

        Booking booking = findBookingAndVerifyUser(bookingId);
        ensureNotExpired(booking);

        if (booking.getBookingStatus() != BookingStatus.RESERVED
                && booking.getBookingStatus() != BookingStatus.GUESTS_ADDED) {
            throw new IllegalStateException("Guests can only be added to a RESERVED booking");
        }

        User user = AppUtils.getCurrentUser();
        Set<Guest> guests = booking.getGuests() != null ? new HashSet<>(booking.getGuests()) : new HashSet<>();

        for (GuestDto guestDto : guestDtoList) {
            Guest guest;
            if (guestDto.getId() != null) {
                guest = guestRepository.findById(guestDto.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Guest not found with ID: " + guestDto.getId()));
                if (!guest.getUser().equals(user)) {
                    throw new UnAuthorisedException("You do not own guest ID: " + guestDto.getId());
                }
            } else {
                guest = modelMapper.map(guestDto, Guest.class);
                guest.setUser(user);
                guest = guestRepository.save(guest);
            }
            guests.add(guest);
        }

        booking.setGuests(guests);
        booking.setBookingStatus(BookingStatus.GUESTS_ADDED);
        booking = bookingRepository.save(booking);
        return toBookingDto(booking);
    }

    @Override
    @Transactional
    public PaymentResponseDto initiatePayment(Long bookingId) {
        Booking booking = findBookingAndVerifyUser(bookingId);
        ensureNotExpired(booking);

        if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Booking is already confirmed");
        }
        if (booking.getBookingStatus() == BookingStatus.CANCELLED
                || booking.getBookingStatus() == BookingStatus.EXPIRED) {
            throw new IllegalStateException("Cannot pay for a cancelled or expired booking");
        }

        List<Inventory> lockedInventories = inventoryRepository.findAndLockInventoryByRoomAndDateRange(
                booking.getRoom(), booking.getCheckInDate(), booking.getCheckOutDate()
        );
        if (lockedInventories.isEmpty()) {
            throw new IllegalStateException("Inventory records missing for this booking");
        }

        int updatedRows = inventoryRepository.confirmBooking(
                booking.getRoom(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getRoomsCount()
        );
        if (updatedRows != lockedInventories.size()) {
            throw new IllegalStateException("Unable to confirm reserved inventory for booking ID: " + bookingId);
        }

        String transactionId = "TXN-" + UUID.randomUUID();
        String sessionId = "SES-" + UUID.randomUUID();
        Payment payment = Payment.builder()
                .transactionId(transactionId)
                .paymentStatus(PaymentStatus.CONFIRMED)
                .amount(booking.getAmount())
                .build();
        payment = paymentRepository.save(payment);

        booking.setPayment(payment);
        booking.setPaymentSessionId(sessionId);
        booking.setBookingStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        log.info("Confirmed payment {} for booking ID: {}", transactionId, bookingId);
        return PaymentResponseDto.builder()
                .bookingId(booking.getId())
                .transactionId(transactionId)
                .paymentStatus(payment.getPaymentStatus())
                .bookingStatus(booking.getBookingStatus())
                .amount(booking.getAmount())
                .build();
    }

    @Override
    @Transactional
    public BookingDto cancelBooking(Long bookingId) {
        Booking booking = findBookingAndVerifyUser(bookingId);

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled");
        }
        if (booking.getBookingStatus() == BookingStatus.EXPIRED) {
            throw new IllegalStateException("Cannot cancel an expired booking");
        }

        inventoryRepository.findAndLockInventoryByRoomAndDateRange(
                booking.getRoom(), booking.getCheckInDate(), booking.getCheckOutDate()
        );

        if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            inventoryRepository.cancelConfirmedBooking(
                    booking.getRoom(),
                    booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    booking.getRoomsCount()
            );
            if (booking.getPayment() != null) {
                booking.getPayment().setPaymentStatus(PaymentStatus.CANCELLED);
                paymentRepository.save(booking.getPayment());
            }
        } else {
            inventoryRepository.releaseReservedInventory(
                    booking.getRoom(),
                    booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    booking.getRoomsCount()
            );
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        booking = bookingRepository.save(booking);
        log.info("Cancelled booking ID: {}", bookingId);
        return toBookingDto(booking);
    }

    @Override
    @Transactional
    public BookingStatusResponseDto getBookingStatus(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
        User currentUser = AppUtils.getCurrentUser();
        boolean isBookingUser = booking.getUser().equals(currentUser);
        boolean isHotelOwner = booking.getHotel().getOwner() != null && booking.getHotel().getOwner().equals(currentUser);
        if (!isBookingUser && !isHotelOwner) {
            throw new UnAuthorisedException("You are not authorized to view booking ID: " + bookingId);
        }
        return new BookingStatusResponseDto(booking.getBookingStatus());
    }

    @Override
    @Transactional
    public List<BookingDto> getMyBookings() {
        User user = AppUtils.getCurrentUser();
        return bookingRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toBookingDto)
                .toList();
    }

    @Override
    @Transactional
    public List<BookingDto> getAllBookingsByHotelId(Long hotelId) {
        Hotel hotel = findHotelAndVerifyOwnership(hotelId);
        return bookingRepository.findByHotel(hotel)
                .stream()
                .map(this::toBookingDto)
                .toList();
    }

    @Override
    @Transactional
    public HotelReportDto getHotelReport(Long hotelId, LocalDate startDate, LocalDate endDate) {
        Hotel hotel = findHotelAndVerifyOwnership(hotelId);
        if (endDate.isBefore(startDate)) {
            throw new BadRequestException("End date cannot be before start date");
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<Booking> confirmedBookings = bookingRepository
                .findByHotelAndCreatedAtBetween(hotel, startDateTime, endDateTime)
                .stream()
                .filter(b -> b.getBookingStatus() == BookingStatus.CONFIRMED)
                .toList();

        long count = confirmedBookings.size();
        BigDecimal totalRevenue = confirmedBookings.stream()
                .map(Booking::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal avgRevenue = count == 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : totalRevenue.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);

        return new HotelReportDto(count, totalRevenue, avgRevenue);
    }

    @Override
    @Transactional
    public int expireUnpaidBookings() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(bookingExpirationMinutes);
        List<Booking> expiredCandidates = bookingRepository.findByBookingStatusInAndCreatedAtBefore(
                List.of(BookingStatus.RESERVED, BookingStatus.GUESTS_ADDED, BookingStatus.PAYMENT_PENDING),
                cutoff
        );

        for (Booking booking : expiredCandidates) {
            inventoryRepository.findAndLockInventoryByRoomAndDateRange(
                    booking.getRoom(), booking.getCheckInDate(), booking.getCheckOutDate()
            );
            inventoryRepository.releaseReservedInventory(
                    booking.getRoom(),
                    booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    booking.getRoomsCount()
            );
            booking.setBookingStatus(BookingStatus.EXPIRED);
        }

        if (!expiredCandidates.isEmpty()) {
            bookingRepository.saveAll(expiredCandidates);
            log.info("Expired {} unpaid bookings", expiredCandidates.size());
        }
        return expiredCandidates.size();
    }

    private Booking findBookingAndVerifyUser(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
        User currentUser = AppUtils.getCurrentUser();
        if (!booking.getUser().equals(currentUser)) {
            throw new UnAuthorisedException("Booking does not belong to current user");
        }
        return booking;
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

    private void ensureNotExpired(Booking booking) {
        if (booking.getCreatedAt() != null
                && booking.getCreatedAt().plusMinutes(bookingExpirationMinutes).isBefore(LocalDateTime.now())) {
            inventoryRepository.releaseReservedInventory(
                    booking.getRoom(),
                    booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    booking.getRoomsCount()
            );
            booking.setBookingStatus(BookingStatus.EXPIRED);
            bookingRepository.save(booking);
            throw new IllegalStateException("Booking has expired");
        }
    }

    private BookingDto toBookingDto(Booking booking) {
        BookingDto dto = new BookingDto();
        dto.setId(booking.getId());
        dto.setHotelId(booking.getHotel().getId());
        dto.setRoomId(booking.getRoom().getId());
        dto.setUserId(booking.getUser().getId());
        dto.setRoomsCount(booking.getRoomsCount());
        dto.setCheckInDate(booking.getCheckInDate());
        dto.setCheckOutDate(booking.getCheckOutDate());
        dto.setCreatedAt(booking.getCreatedAt());
        dto.setUpdatedAt(booking.getUpdatedAt());
        dto.setBookingStatus(booking.getBookingStatus());
        dto.setAmount(booking.getAmount());
        if (booking.getGuests() != null) {
            dto.setGuests(booking.getGuests().stream()
                    .map(guest -> modelMapper.map(guest, GuestDto.class))
                    .collect(Collectors.toSet()));
        }
        if (booking.getPayment() != null) {
            dto.setPaymentStatus(booking.getPayment().getPaymentStatus());
            dto.setTransactionId(booking.getPayment().getTransactionId());
        }
        return dto;
    }
}
