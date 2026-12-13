import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse, Booking, Guest, PaymentResponse } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class BookingService {
  private readonly http = inject(HttpClient);
  private readonly apiBase = '/api/v1';

  initBooking(payload: {
    hotelId: number;
    roomId: number;
    checkInDate: string;
    checkOutDate: string;
    roomsCount: number;
  }): Observable<ApiResponse<Booking>> {
    return this.http.post<ApiResponse<Booking>>(`${this.apiBase}/bookings/init`, payload);
  }

  addGuests(bookingId: number, guests: Guest[]): Observable<ApiResponse<Booking>> {
    return this.http.post<ApiResponse<Booking>>(
      `${this.apiBase}/bookings/${bookingId}/addGuests`,
      guests
    );
  }

  payBooking(bookingId: number): Observable<ApiResponse<PaymentResponse>> {
    return this.http.post<ApiResponse<PaymentResponse>>(
      `${this.apiBase}/bookings/${bookingId}/payments`,
      {}
    );
  }

  cancelBooking(bookingId: number): Observable<ApiResponse<Booking>> {
    return this.http.post<ApiResponse<Booking>>(
      `${this.apiBase}/bookings/${bookingId}/cancel`,
      {}
    );
  }

  getMyBookings(): Observable<ApiResponse<Booking[]>> {
    return this.http.get<ApiResponse<Booking[]>>(`${this.apiBase}/users/myBookings`);
  }

  getGuests(): Observable<ApiResponse<Guest[]>> {
    return this.http.get<ApiResponse<Guest[]>>(`${this.apiBase}/users/guests`);
  }

  addGuest(guest: Guest): Observable<ApiResponse<Guest>> {
    return this.http.post<ApiResponse<Guest>>(`${this.apiBase}/users/guests`, guest);
  }

  deleteGuest(guestId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiBase}/users/guests/${guestId}`);
  }
}
