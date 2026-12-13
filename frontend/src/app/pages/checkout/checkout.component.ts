import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Booking, Gender, Guest, PaymentResponse } from '../../core/models/api.models';
import { BookingService } from '../../core/services/booking.service';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="container checkout-wrap">
      <a routerLink="/my-bookings" class="back-link">← Ir a Mis Reservas</a>

      @if (error()) {
        <div class="alert alert-error">{{ error() }}</div>
      }

      @if (paymentReceipt(); as receipt) {
        <div class="card receipt-card">
          <span class="badge badge-confirmed">Reserva Confirmada</span>
          <h1>¡Tu pago fue procesado con éxito!</h1>
          <p>ID de Reserva: <strong>#{{ receipt.bookingId }}</strong></p>
          <p>Transacción: <strong>{{ receipt.transactionId }}</strong></p>
          <p>Monto pagado: <strong>\${{ receipt.amount | number:'1.2-2' }}</strong></p>
          <div class="actions">
            <a routerLink="/my-bookings" class="btn btn-primary">Ver mis reservas</a>
            <a routerLink="/" class="btn btn-outline">Seguir explorando</a>
          </div>
        </div>
      } @else {
        @if (booking(); as b) {
          <div class="checkout-grid">
            <div class="card">
              <h2>1. Datos de los huéspedes</h2>
              <p class="muted">Agrega al menos un huésped para confirmar tu reserva #{{ b.id }}.</p>

              @for (g of guestsForm; track $index) {
                <div class="guest-row">
                  <div class="form-group">
                    <label>Nombre completo</label>
                    <input class="form-control" [(ngModel)]="g.name" placeholder="Ej. Ana López" />
                  </div>
                  <div class="form-group">
                    <label>Género</label>
                    <select class="form-control" [(ngModel)]="g.gender">
                      <option value="FEMALE">Femenino</option>
                      <option value="MALE">Masculino</option>
                      <option value="OTHER">Otro</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>Edad</label>
                    <input class="form-control" type="number" min="0" max="120" [(ngModel)]="g.age" />
                  </div>
                </div>
              }

              <div class="guest-actions">
                <button type="button" class="btn btn-outline btn-sm" (click)="addGuestRow()">
                  + Otro huésped
                </button>
                <button
                  type="button"
                  class="btn btn-primary"
                  [disabled]="savingGuests() || b.bookingStatus === 'CONFIRMED'"
                  (click)="saveGuestsAndPay()"
                >
                  {{ savingGuests() ? 'Procesando pago...' : 'Confirmar huéspedes y pagar' }}
                </button>
              </div>
            </div>

            <aside class="card summary-card">
              <h3>Resumen de reserva</h3>
              <div class="summary-row">
                <span>Estado:</span>
                <span class="badge badge-reserved">{{ b.bookingStatus }}</span>
              </div>
              <div class="summary-row">
                <span>Check-in:</span>
                <strong>{{ b.checkInDate }}</strong>
              </div>
              <div class="summary-row">
                <span>Check-out:</span>
                <strong>{{ b.checkOutDate }}</strong>
              </div>
              <div class="summary-row">
                <span>Habitaciones:</span>
                <strong>{{ b.roomsCount }}</strong>
              </div>
              <hr />
              <div class="summary-row total-row">
                <span>Total a pagar:</span>
                <strong>\${{ b.amount | number:'1.2-2' }}</strong>
              </div>
              <button
                type="button"
                class="btn btn-outline cancel-btn"
                (click)="cancelBooking()"
              >
                Cancelar reserva
              </button>
            </aside>
          </div>
        } @else {
          <div class="card">Cargando reserva...</div>
        }
      }
    </div>
  `,
  styles: [`
    .checkout-wrap { padding: 24px 16px 56px; }
    .back-link { display: inline-block; margin-bottom: 14px; font-weight: 600; color: var(--muted); }
    .checkout-grid {
      display: grid;
      grid-template-columns: 1fr 340px;
      gap: 24px;
      align-items: start;
    }
    .muted { color: var(--muted); font-size: 0.9rem; margin-bottom: 18px; }
    .guest-row {
      display: grid;
      grid-template-columns: 1.6fr 1fr 0.7fr;
      gap: 12px;
      padding: 12px;
      background: var(--bg-soft);
      border-radius: 10px;
      margin-bottom: 12px;
    }
    .guest-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 12px;
      margin-top: 12px;
    }
    .summary-card h3 { margin: 0 0 16px; }
    .summary-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;
      font-size: 0.94rem;
    }
    .total-row { font-size: 1.15rem; margin-top: 10px; }
    .cancel-btn { width: 100%; margin-top: 14px; color: var(--danger); }
    .receipt-card { max-width: 540px; margin: 20px auto; text-align: center; }
    .receipt-card h1 { margin: 14px 0; font-size: 1.6rem; }
    .actions { display: flex; justify-content: center; gap: 12px; margin-top: 20px; flex-wrap: wrap; }
    @media (max-width: 860px) {
      .checkout-grid { grid-template-columns: 1fr; }
    }
    @media (max-width: 600px) {
      .guest-row { grid-template-columns: 1fr; }
    }
  `]
})
export class CheckoutComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly bookingService = inject(BookingService);

  booking = signal<Booking | null>(null);
  paymentReceipt = signal<PaymentResponse | null>(null);
  savingGuests = signal(false);
  error = signal('');

  guestsForm: Guest[] = [{ name: '', gender: 'FEMALE' as Gender, age: 25 }];
  private bookingId = 0;

  ngOnInit(): void {
    this.bookingId = Number(this.route.snapshot.paramMap.get('id'));
    this.bookingService.getMyBookings().subscribe({
      next: (res) => {
        const found = res.data.find((b) => b.id === this.bookingId) ?? null;
        if (!found) {
          this.error.set('No se encontró la reserva solicitada.');
          return;
        }
        this.booking.set(found);
      },
      error: (err) => this.error.set(err.error?.error?.message || 'Error al cargar reserva')
    });
  }

  addGuestRow(): void {
    this.guestsForm.push({ name: '', gender: 'MALE', age: 28 });
  }

  saveGuestsAndPay(): void {
    const validGuests = this.guestsForm.filter((g) => g.name.trim().length > 0);
    if (validGuests.length === 0) {
      this.error.set('Ingresa al menos el nombre de un huésped.');
      return;
    }

    this.error.set('');
    this.savingGuests.set(true);

    this.bookingService.addGuests(this.bookingId, validGuests).subscribe({
      next: () => {
        this.bookingService.payBooking(this.bookingId).subscribe({
          next: (payRes) => {
            this.savingGuests.set(false);
            this.paymentReceipt.set(payRes.data);
          },
          error: (err) => {
            this.savingGuests.set(false);
            this.error.set(err.error?.error?.message || 'Error al procesar el pago');
          }
        });
      },
      error: (err) => {
        this.savingGuests.set(false);
        this.error.set(err.error?.error?.message || 'Error al registrar huéspedes');
      }
    });
  }

  cancelBooking(): void {
    this.bookingService.cancelBooking(this.bookingId).subscribe({
      next: () => this.router.navigate(['/my-bookings']),
      error: (err) => this.error.set(err.error?.error?.message || 'No se pudo cancelar')
    });
  }
}
