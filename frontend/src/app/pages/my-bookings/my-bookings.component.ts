import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Booking } from '../../core/models/api.models';
import { BookingService } from '../../core/services/booking.service';

@Component({
  selector: 'app-my-bookings',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="container page-wrap">
      <div class="header-row">
        <h1>Mis Reservas</h1>
        <a routerLink="/" class="btn btn-outline btn-sm">Explorar hoteles</a>
      </div>

      @if (error()) {
        <div class="alert alert-error">{{ error() }}</div>
      }

      @if (loading()) {
        <div class="card">Cargando tus reservas...</div>
      } @else if (bookings().length === 0) {
        <div class="card empty">
          <h3>Aún no tienes reservas</h3>
          <p>Explora nuestros destinos y reserva tu próxima estancia.</p>
          <a routerLink="/" class="btn btn-primary">Buscar alojamientos</a>
        </div>
      } @else {
        <div class="bookings-list">
          @for (b of bookings(); track b.id) {
            <div class="card booking-card">
              <div class="booking-main">
                <div class="booking-top">
                  <h3>Reserva #{{ b.id }}</h3>
                  <span class="badge" [ngClass]="statusClass(b.bookingStatus)">
                    {{ b.bookingStatus }}
                  </span>
                </div>
                <p class="dates">
                  Check-in: <strong>{{ b.checkInDate }}</strong> • Check-out: <strong>{{ b.checkOutDate }}</strong>
                </p>
                <p class="meta">
                  Hotel ID: #{{ b.hotelId }} • Habitación ID: #{{ b.roomId }} • Habitaciones: {{ b.roomsCount }}
                </p>
                @if (b.transactionId) {
                  <p class="txn">Transacción: {{ b.transactionId }}</p>
                }
              </div>

              <div class="booking-side">
                <div class="amount">\${{ b.amount | number:'1.2-2' }}</div>
                <div class="actions">
                  @if (b.bookingStatus === 'RESERVED' || b.bookingStatus === 'GUESTS_ADDED') {
                    <a [routerLink]="['/checkout', b.id]" class="btn btn-primary btn-sm">
                      Completar pago
                    </a>
                  }
                  @if (b.bookingStatus !== 'CANCELLED' && b.bookingStatus !== 'EXPIRED') {
                    <button
                      type="button"
                      class="btn btn-outline btn-sm"
                      (click)="cancel(b.id)"
                    >
                      Cancelar
                    </button>
                  }
                </div>
              </div>
            </div>
          }
        </div>
      }
    </div>
  `,
  styles: [`
    .page-wrap { padding: 28px 16px 56px; }
    .header-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      gap: 12px;
    }
    .header-row h1 { margin: 0; font-size: 1.6rem; }
    .bookings-list { display: flex; flex-direction: column; gap: 16px; }
    .booking-card {
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 16px;
      flex-wrap: wrap;
    }
    .booking-top { display: flex; align-items: center; gap: 10px; margin-bottom: 6px; }
    .booking-top h3 { margin: 0; }
    .dates, .meta, .txn { margin: 4px 0; font-size: 0.9rem; color: var(--muted); }
    .booking-side { text-align: right; display: flex; flex-direction: column; gap: 10px; align-items: flex-end; }
    .amount { font-size: 1.3rem; font-weight: 700; }
    .actions { display: flex; gap: 8px; flex-wrap: wrap; }
    .empty { text-align: center; padding: 36px; }
    @media (max-width: 640px) {
      .booking-side { width: 100%; align-items: flex-start; text-align: left; }
    }
  `]
})
export class MyBookingsComponent implements OnInit {
  private readonly bookingService = inject(BookingService);

  bookings = signal<Booking[]>([]);
  loading = signal(true);
  error = signal('');

  ngOnInit(): void {
    this.loadBookings();
  }

  loadBookings(): void {
    this.loading.set(true);
    this.bookingService.getMyBookings().subscribe({
      next: (res) => {
        this.bookings.set(res.data ?? []);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.error?.error?.message || 'Error al cargar reservas');
        this.loading.set(false);
      }
    });
  }

  cancel(bookingId: number): void {
    this.bookingService.cancelBooking(bookingId).subscribe({
      next: () => this.loadBookings(),
      error: (err) => this.error.set(err.error?.error?.message || 'No se pudo cancelar la reserva')
    });
  }

  statusClass(status: string): string {
    switch (status) {
      case 'CONFIRMED':
        return 'badge-confirmed';
      case 'RESERVED':
      case 'GUESTS_ADDED':
      case 'PAYMENT_PENDING':
        return 'badge-reserved';
      case 'CANCELLED':
        return 'badge-cancelled';
      default:
        return 'badge-neutral';
    }
  }
}
