package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.dto.BookingDto;
import com.horacio.projects.airBnbApp.dto.BookingRequest;
import com.horacio.projects.airBnbApp.dto.BookingStatusResponseDto;
import com.horacio.projects.airBnbApp.dto.GuestDto;
import com.horacio.projects.airBnbApp.dto.HotelReportDto;
import com.horacio.projects.airBnbApp.dto.PaymentResponseDto;
import java.time.LocalDate;
import java.util.List;

public interface BookingService {
    BookingDto initialiseBooking(BookingRequest bookingRequest);
    BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList);
    PaymentResponseDto initiatePayment(Long bookingId);
    BookingDto cancelBooking(Long bookingId);
    BookingStatusResponseDto getBookingStatus(Long bookingId);
    List<BookingDto> getMyBookings();
    List<BookingDto> getAllBookingsByHotelId(Long hotelId);
    HotelReportDto getHotelReport(Long hotelId, LocalDate startDate, LocalDate endDate);
    int expireUnpaidBookings();
}
