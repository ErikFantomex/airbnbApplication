import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HotelInfo, Room } from '../../core/models/api.models';
import { AuthService } from '../../core/services/auth.service';
import { BookingService } from '../../core/services/booking.service';
import { HotelService } from '../../core/services/hotel.service';

@Component({
  selector: 'app-hotel-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="container page-wrap">
      <a routerLink="/" class="back-link">← Volver a explorar</a>

      @if (error()) {
        <div class="alert alert-error">{{ error() }}</div>
      }

      @if (loading()) {
        <div class="card">Cargando información del hotel...</div>
      } @else {
        @if (hotelInfo(); as info) {
          <div class="hotel-header">
            <div>
              <h1>{{ info.hotel.name }}</h1>
              <p class="subtitle">{{ info.hotel.city }} • {{ info.hotel.contactInfo.address }}</p>
            </div>
            <span class="badge badge-confirmed">Activo</span>
          </div>

          <div class="gallery">
            @for (photo of info.hotel.photos; track photo) {
              <img [src]="photo" [alt]="info.hotel.name" />
            }
          </div>

          <div class="detail-grid">
            <div>
              <div class="card section-card">
                <h3>Amenidades del hotel</h3>
                <div class="chips">
                  @for (amenity of info.hotel.amenities; track amenity) {
                    <span class="chip">{{ amenity }}</span>
                  }
                </div>
                <div class="contact-box">
                  <p><strong>Teléfono:</strong> {{ info.hotel.contactInfo.phoneNumber }}</p>
                  <p><strong>Correo:</strong> {{ info.hotel.contactInfo.email }}</p>
                </div>
              </div>

              <h2 class="rooms-title">Habitaciones disponibles</h2>
              <div class="rooms-list">
                @for (room of info.rooms; track room.id) {
                  <div class="card room-card">
                    <img
                      class="room-img"
                      [src]="room.photos[0] || 'https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=800&q=80'"
                      [alt]="room.type"
                    />
                    <div class="room-info">
                      <h3>{{ room.type }}</h3>
                      <p class="room-meta">
                        Capacidad: {{ room.capacity }} personas • Inventario total: {{ room.totalCount }}
                      </p>
                      <div class="chips">
                        @for (a of room.amenities; track a) {
                          <span class="chip">{{ a }}</span>
                        }
                      </div>
                      <div class="room-action">
                        <div>
                          <strong class="room-price">\${{ room.basePrice | number:'1.0-2' }}</strong>
                          <span class="muted"> / noche base</span>
                        </div>
                        <button
                          class="btn btn-primary"
                          [disabled]="reservingRoomId() === room.id"
                          (click)="reserveRoom(room)"
                        >
                          {{ reservingRoomId() === room.id ? 'Reservando...' : 'Reservar ahora' }}
                        </button>
                      </div>
                    </div>
                  </div>
                }
              </div>
            </div>

            <aside>
              <div class="card booking-box">
                <h3>Fechas de tu estancia</h3>
                <div class="form-group">
                  <label>Check-in</label>
                  <input class="form-control" type="date" [(ngModel)]="startDate" />
                </div>
                <div class="form-group">
                  <label>Check-out</label>
                  <input class="form-control" type="date" [(ngModel)]="endDate" />
                </div>
                <div class="form-group">
                  <label>Habitaciones</label>
                  <input class="form-control" type="number" min="1" max="10" [(ngModel)]="roomsCount" />
                </div>
                <p class="hint">
                  El precio final incluye tarifas dinámicas calculadas al iniciar la reserva.
                </p>
              </div>
            </aside>
          </div>
        }
      }
    </div>
  `,
  styles: [`
    .page-wrap { padding: 24px 16px 56px; }
    .back-link { display: inline-block; margin-bottom: 14px; font-weight: 600; color: var(--muted); }
    .hotel-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      gap: 12px;
      margin-bottom: 18px;
    }
    .hotel-header h1 { margin: 0 0 4px; font-size: clamp(1.5rem, 3vw, 2rem); }
    .subtitle { margin: 0; color: var(--muted); }
    .gallery {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
      gap: 12px;
      margin-bottom: 24px;
    }
    .gallery img {
      width: 100%;
      height: 240px;
      object-fit: cover;
      border-radius: var(--radius);
    }
    .detail-grid {
      display: grid;
      grid-template-columns: 1fr 320px;
      gap: 24px;
      align-items: start;
    }
    .section-card { margin-bottom: 24px; }
    .section-card h3 { margin: 0 0 12px; }
    .chips { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 12px; }
    .chip {
      background: var(--bg-soft);
      border: 1px solid var(--border);
      padding: 4px 10px;
      border-radius: 999px;
      font-size: 0.82rem;
    }
    .contact-box p { margin: 4px 0; font-size: 0.9rem; color: var(--muted); }
    .rooms-title { margin: 0 0 14px; font-size: 1.25rem; }
    .rooms-list { display: flex; flex-direction: column; gap: 16px; }
    .room-card {
      display: grid;
      grid-template-columns: 220px 1fr;
      gap: 16px;
      padding: 14px;
    }
    .room-img {
      width: 100%;
      height: 160px;
      object-fit: cover;
      border-radius: 10px;
    }
    .room-info { display: flex; flex-direction: column; }
    .room-info h3 { margin: 0 0 4px; }
    .room-meta { margin: 0 0 10px; font-size: 0.88rem; color: var(--muted); }
    .room-action {
      margin-top: auto;
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 10px;
    }
    .room-price { font-size: 1.2rem; }
    .muted { color: var(--muted); font-size: 0.85rem; }
    .booking-box { position: sticky; top: 84px; }
    .booking-box h3 { margin: 0 0 14px; }
    .hint { font-size: 0.82rem; color: var(--muted); margin: 8px 0 0; }
    @media (max-width: 900px) {
      .detail-grid { grid-template-columns: 1fr; }
      .booking-box { position: static; order: -1; }
    }
    @media (max-width: 600px) {
      .room-card { grid-template-columns: 1fr; }
    }
  `]
})
export class HotelDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly hotelService = inject(HotelService);
  private readonly bookingService = inject(BookingService);
  private readonly authService = inject(AuthService);

  hotelInfo = signal<HotelInfo | null>(null);
  loading = signal(true);
  error = signal('');
  reservingRoomId = signal<number | null>(null);

  startDate = '';
  endDate = '';
  roomsCount = 1;
  private hotelId = 0;

  ngOnInit(): void {
    this.hotelId = Number(this.route.snapshot.paramMap.get('id'));
    const qp = this.route.snapshot.queryParamMap;
    this.startDate = qp.get('startDate') || this.offsetDate(3);
    this.endDate = qp.get('endDate') || this.offsetDate(5);
    this.roomsCount = Number(qp.get('roomsCount') || 1);

    this.hotelService.getHotelInfo(this.hotelId).subscribe({
      next: (res) => {
        this.hotelInfo.set(res.data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.error?.error?.message || 'No se pudo cargar el hotel');
        this.loading.set(false);
      }
    });
  }

  reserveRoom(room: Room): void {
    if (!this.authService.isLoggedIn()) {
      this.router.navigate(['/login']);
      return;
    }
    if (!room.id) return;

    this.error.set('');
    this.reservingRoomId.set(room.id);

    this.bookingService
      .initBooking({
        hotelId: this.hotelId,
        roomId: room.id,
        checkInDate: this.startDate,
        checkOutDate: this.endDate,
        roomsCount: this.roomsCount
      })
      .subscribe({
        next: (res) => {
          this.reservingRoomId.set(null);
          this.router.navigate(['/checkout', res.data.id]);
        },
        error: (err) => {
          this.reservingRoomId.set(null);
          this.error.set(err.error?.error?.message || 'No se pudo iniciar la reserva');
        }
      });
  }

  private offsetDate(days: number): string {
    const d = new Date();
    d.setDate(d.getDate() + days);
    return d.toISOString().split('T')[0];
  }
}
