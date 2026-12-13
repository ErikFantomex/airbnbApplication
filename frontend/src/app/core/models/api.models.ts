export interface ApiError {
  status: string;
  message: string;
  subErrors?: string[];
}

export interface ApiResponse<T> {
  timeStamp: string;
  data: T;
  error: ApiError | null;
}

export type Role = 'GUEST' | 'HOTEL_MANAGER';
export type Gender = 'MALE' | 'FEMALE' | 'OTHER';
export type BookingStatus =
  | 'RESERVED'
  | 'GUESTS_ADDED'
  | 'PAYMENT_PENDING'
  | 'CONFIRMED'
  | 'CANCELLED'
  | 'EXPIRED';

export interface User {
  id: number;
  email: string;
  name: string;
  dateOfBirth?: string;
  gender?: Gender;
  roles: Role[];
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
}

export interface HotelContactInfo {
  address: string;
  phoneNumber: string;
  email: string;
  location: string;
}

export interface Hotel {
  id?: number;
  name: string;
  city: string;
  photos: string[];
  amenities: string[];
  contactInfo: HotelContactInfo;
  active?: boolean;
}

export interface HotelPrice {
  hotel: Hotel;
  price: number;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface Room {
  id?: number;
  type: string;
  basePrice: number;
  photos: string[];
  amenities: string[];
  totalCount: number;
  capacity: number;
}

export interface HotelInfo {
  hotel: Hotel;
  rooms: Room[];
}

export interface Guest {
  id?: number;
  name: string;
  gender: Gender;
  age: number;
}

export interface Booking {
  id: number;
  hotelId: number;
  roomId: number;
  userId: number;
  roomsCount: number;
  checkInDate: string;
  checkOutDate: string;
  createdAt: string;
  bookingStatus: BookingStatus;
  guests: Guest[];
  amount: number;
  paymentStatus?: string;
  transactionId?: string;
}

export interface PaymentResponse {
  bookingId: number;
  transactionId: string;
  paymentStatus: string;
  bookingStatus: BookingStatus;
  amount: number;
}

export interface HotelReport {
  bookingCount: number;
  totalRevenue: number;
  avgRevenue: number;
}
