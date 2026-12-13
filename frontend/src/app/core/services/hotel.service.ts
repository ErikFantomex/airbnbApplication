import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ApiResponse,
  Booking,
  Hotel,
  HotelInfo,
  HotelPrice,
  HotelReport,
  PageResponse,
  Room
} from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class HotelService {
  private readonly http = inject(HttpClient);
  private readonly apiBase = '/api/v1';

  searchHotels(
    city: string,
    startDate: string,
    endDate: string,
    roomsCount = 1,
    page = 0,
    size = 12
  ): Observable<ApiResponse<PageResponse<HotelPrice>>> {
    const params = new HttpParams()
      .set('city', city)
      .set('startDate', startDate)
      .set('endDate', endDate)
      .set('roomsCount', roomsCount)
      .set('page', page)
      .set('size', size);

    return this.http.get<ApiResponse<PageResponse<HotelPrice>>>(`${this.apiBase}/hotels/search`, {
      params
    });
  }

  getHotelInfo(hotelId: number): Observable<ApiResponse<HotelInfo>> {
    return this.http.get<ApiResponse<HotelInfo>>(`${this.apiBase}/hotels/${hotelId}/info`);
  }

  getMyHotels(): Observable<ApiResponse<Hotel[]>> {
    return this.http.get<ApiResponse<Hotel[]>>(`${this.apiBase}/admin/hotels`);
  }

  createHotel(hotel: Hotel): Observable<ApiResponse<Hotel>> {
    return this.http.post<ApiResponse<Hotel>>(`${this.apiBase}/admin/hotels`, hotel);
  }

  activateHotel(hotelId: number): Observable<void> {
    return this.http.patch<void>(`${this.apiBase}/admin/hotels/${hotelId}/activate`, {});
  }

  deleteHotel(hotelId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiBase}/admin/hotels/${hotelId}`);
  }

  createRoom(hotelId: number, room: Room): Observable<ApiResponse<Room>> {
    return this.http.post<ApiResponse<Room>>(
      `${this.apiBase}/admin/hotels/${hotelId}/rooms`,
      room
    );
  }

  getHotelRooms(hotelId: number): Observable<ApiResponse<Room[]>> {
    return this.http.get<ApiResponse<Room[]>>(`${this.apiBase}/admin/hotels/${hotelId}/rooms`);
  }

  getHotelBookings(hotelId: number): Observable<ApiResponse<Booking[]>> {
    return this.http.get<ApiResponse<Booking[]>>(
      `${this.apiBase}/admin/hotels/${hotelId}/bookings`
    );
  }

  getHotelReport(hotelId: number): Observable<ApiResponse<HotelReport>> {
    return this.http.get<ApiResponse<HotelReport>>(
      `${this.apiBase}/admin/hotels/${hotelId}/reports`
    );
  }
}
