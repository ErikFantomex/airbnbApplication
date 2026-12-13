import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Hotel, HotelReport, Room } from '../../core/models/api.models';
import { AuthService } from '../../core/services/auth.service';
import { HotelService } from '../../core/services/hotel.service';

@Component({
  selector: 'app-host-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="container page-wrap">
      <h1>Panel de Anfitrión (Host)</h1>

      @if (error()) {
        <div class="alert alert-error">{{ error() }}</div>
      }
      @if (success()) {
        <div class="alert alert-success">{{ success() }}</div>
      }

      @if (!authService.isHost()) {
        <div class="card promo-card">
          <h2>Conviértete en Anfitrión</h2>
          <p>
            Actualmente tu cuenta tiene rol de viajero (GUEST). Habilita el rol de
            <strong>HOTEL_MANAGER</strong> para publicar hoteles, administrar habitaciones y ver reportes.
          </p>
          <button class="btn btn-primary" (click)="becomeHost()">
            Habilitar rol de Anfitrión ahora
          </button>
        </div>
      } @else {
        <div class="dashboard-grid">
          <div class="card">
            <h2>Crear nuevo hotel</h2>
            <form (ngSubmit)="createHotel()">
              <div class="form-group">
                <label>Nombre del hotel</label>
                <input class="form-control" [(ngModel)]="newHotel.name" name="hName" required />
              </div>
              <div class="form-group">
                <label>Ciudad</label>
                <input class="form-control" [(ngModel)]="newHotel.city" name="hCity" required />
              </div>
              <div class="form-group">
                <label>Dirección</label>
                <input class="form-control" [(ngModel)]="newHotel.contactInfo.address" name="hAddr" required />
              </div>
              <div class="two-cols">
                <div class="form-group">
                  <label>Teléfono</label>
                  <input class="form-control" [(ngModel)]="newHotel.contactInfo.phoneNumber" name="hPhone" required />
                </div>
                <div class="form-group">
                  <label>Correo</label>
                  <input class="form-control" [(ngModel)]="newHotel.contactInfo.email" name="hEmail" required />
                </div>
              </div>
              <button class="btn btn-primary" type="submit">Guardar hotel</button>
            </form>
          </div>

          <div class="card">
            <h2>Agregar habitación a un hotel</h2>
            <form (ngSubmit)="createRoom()">
              <div class="form-group">
                <label>Hotel</label>
                <select class="form-control" [(ngModel)]="selectedHotelId" name="rHotelId" required>
                  @for (h of hotels(); track h.id) {
                    <option [ngValue]="h.id">{{ h.name }} ({{ h.city }})</option>
                  }
                </select>
              </div>
              <div class="form-group">
                <label>Tipo de habitación</label>
                <input class="form-control" [(ngModel)]="newRoom.type" name="rType" placeholder="Ej. Suite Junior" required />
              </div>
              <div class="three-cols">
                <div class="form-group">
                  <label>Precio base</label>
                  <input class="form-control" type="number" min="1" [(ngModel)]="newRoom.basePrice" name="rPrice" required />
                </div>
                <div class="form-group">
                  <label>Cantidad</label>
                  <input class="form-control" type="number" min="1" [(ngModel)]="newRoom.totalCount" name="rCount" required />
                </div>
                <div class="form-group">
                  <label>Capacidad</label>
                  <input class="form-control" type="number" min="1" [(ngModel)]="newRoom.capacity" name="rCap" required />
                </div>
              </div>
              <button class="btn btn-primary" type="submit" [disabled]="!selectedHotelId">
                Agregar habitación
              </button>
            </form>
          </div>
        </div>

        <h2 class="section-title">Mis Hoteles</h2>
        <div class="hotels-list">
          @for (h of hotels(); track h.id) {
            <div class="card hotel-item">
              <div>
                <div class="hotel-title-row">
                  <h3>{{ h.name }}</h3>
                  <span class="badge" [class.badge-confirmed]="h.active" [class.badge-reserved]="!h.active">
                    {{ h.active ? 'Activo' : 'Inactivo' }}
                  </span>
                </div>
                <p class="muted">{{ h.city }} • {{ h.contactInfo.address }}</p>
              </div>

              <div class="hotel-actions">
                @if (!h.active && h.id) {
                  <button class="btn btn-primary btn-sm" (click)="activate(h.id)">
                    Activar (1 año inventario)
                  </button>
                }
                @if (h.id) {
                  <button class="btn btn-outline btn-sm" (click)="loadReport(h.id)">
                    Ver reporte
                  </button>
                  <button class="btn btn-danger btn-sm" (click)="removeHotel(h.id)">
                    Eliminar
                  </button>
                }
              </div>
            </div>
          }
        </div>

        @if (selectedReport(); as report) {
          <div class="card report-box">
            <h3>Reporte del último mes</h3>
            <div class="report-stats">
              <div>
                <span>Reservas confirmadas</span>
                <strong>{{ report.bookingCount }}</strong>
              </div>
              <div>
                <span>Ingresos totales</span>
                <strong>\${{ report.totalRevenue | number:'1.2-2' }}</strong>
              </div>
              <div>
                <span>Ingreso promedio</span>
                <strong>\${{ report.avgRevenue | number:'1.2-2' }}</strong>
              </div>
            </div>
          </div>
        }
      }
    </div>
  `,
  styles: [`
    .page-wrap { padding: 28px 16px 56px; }
    h1 { margin: 0 0 20px; font-size: 1.7rem; }
    .promo-card { max-width: 620px; }
    .dashboard-grid {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 20px;
      margin-bottom: 28px;
    }
    .two-cols { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
    .three-cols { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 12px; }
    .section-title { margin: 0 0 14px; font-size: 1.3rem; }
    .hotels-list { display: flex; flex-direction: column; gap: 14px; }
    .hotel-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 14px;
      flex-wrap: wrap;
    }
    .hotel-title-row { display: flex; align-items: center; gap: 10px; }
    .hotel-title-row h3 { margin: 0; }
    .muted { margin: 4px 0 0; color: var(--muted); font-size: 0.9rem; }
    .hotel-actions { display: flex; gap: 8px; flex-wrap: wrap; }
    .report-box { margin-top: 22px; }
    .report-stats {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
      gap: 16px;
      margin-top: 12px;
    }
    .report-stats div {
      background: var(--bg-soft);
      padding: 14px;
      border-radius: 10px;
      display: flex;
      flex-direction: column;
      gap: 4px;
    }
    .report-stats span { font-size: 0.85rem; color: var(--muted); }
    .report-stats strong { font-size: 1.3rem; }
    @media (max-width: 860px) {
      .dashboard-grid { grid-template-columns: 1fr; }
    }
    @media (max-width: 540px) {
      .two-cols, .three-cols { grid-template-columns: 1fr; }
    }
  `]
})
export class HostDashboardComponent implements OnInit {
  readonly authService = inject(AuthService);
  private readonly hotelService = inject(HotelService);

  hotels = signal<Hotel[]>([]);
  selectedReport = signal<HotelReport | null>(null);
  error = signal('');
  success = signal('');
  selectedHotelId: number | null = null;

  newHotel: Hotel = this.emptyHotel();
  newRoom: Room = this.emptyRoom();

  ngOnInit(): void {
    if (this.authService.isHost()) {
      this.loadHotels();
    }
  }

  becomeHost(): void {
    this.authService.becomeHost().subscribe({
      next: () => {
        this.success.set('¡Listo! Ahora tienes permisos de Anfitrión.');
        this.loadHotels();
      },
      error: (err) => this.error.set(err.error?.error?.message || 'Error al actualizar rol')
    });
  }

  loadHotels(): void {
    this.hotelService.getMyHotels().subscribe({
      next: (res) => {
        const list = res.data ?? [];
        this.hotels.set(list);
        if (!this.selectedHotelId && list.length > 0 && list[0].id) {
          this.selectedHotelId = list[0].id;
        }
      },
      error: (err) => this.error.set(err.error?.error?.message || 'Error al cargar hoteles')
    });
  }

  createHotel(): void {
    this.error.set('');
    this.success.set('');
    this.hotelService.createHotel(this.newHotel).subscribe({
      next: (res) => {
        this.success.set(`Hotel "${res.data.name}" creado. Recuerda activarlo para recibir reservas.`);
        this.newHotel = this.emptyHotel();
        this.loadHotels();
      },
      error: (err) => this.error.set(err.error?.error?.message || 'Error al crear hotel')
    });
  }

  createRoom(): void {
    if (!this.selectedHotelId) return;
    this.error.set('');
    this.success.set('');
    this.hotelService.createRoom(this.selectedHotelId, this.newRoom).subscribe({
      next: (res) => {
        this.success.set(`Habitación "${res.data.type}" agregada correctamente.`);
        this.newRoom = this.emptyRoom();
      },
      error: (err) => this.error.set(err.error?.error?.message || 'Error al crear habitación')
    });
  }

  activate(hotelId: number): void {
    this.hotelService.activateHotel(hotelId).subscribe({
      next: () => {
        this.success.set('Hotel activado con inventario inicializado por 1 año.');
        this.loadHotels();
      },
      error: (err) => this.error.set(err.error?.error?.message || 'Error al activar hotel')
    });
  }

  removeHotel(hotelId: number): void {
    this.hotelService.deleteHotel(hotelId).subscribe({
      next: () => {
        this.success.set('Hotel eliminado.');
        this.loadHotels();
      },
      error: (err) => this.error.set(err.error?.error?.message || 'No se pudo eliminar el hotel')
    });
  }

  loadReport(hotelId: number): void {
    this.hotelService.getHotelReport(hotelId).subscribe({
      next: (res) => this.selectedReport.set(res.data),
      error: (err) => this.error.set(err.error?.error?.message || 'Error al obtener reporte')
    });
  }

  private emptyHotel(): Hotel {
    return {
      name: '',
      city: '',
      photos: ['https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=900&q=80'],
      amenities: ['WiFi', 'Aire Acondicionado'],
      contactInfo: { address: '', phoneNumber: '', email: '', location: '0,0' }
    };
  }

  private emptyRoom(): Room {
    return {
      type: '',
      basePrice: 120,
      photos: ['https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=800&q=80'],
      amenities: ['WiFi', 'TV'],
      totalCount: 3,
      capacity: 2
    };
  }
}
