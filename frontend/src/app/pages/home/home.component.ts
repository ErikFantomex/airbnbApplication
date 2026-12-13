import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HotelPrice } from '../../core/models/api.models';
import { HotelService } from '../../core/services/hotel.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <section class="hero">
      <div class="container">
        <h1>Encuentra tu próximo alojamiento</h1>
        <p>Explora hoteles verificados, tarifas dinámicas y reserva en segundos.</p>

        <form class="search-bar" (ngSubmit)="search()">
          <div class="search-field">
            <label>Ciudad</label>
            <input type="text" [(ngModel)]="city" name="city" placeholder="Ej. Cancun, CDMX..." required />
          </div>
          <div class="search-field">
            <label>Check-in</label>
            <input type="date" [(ngModel)]="startDate" name="startDate" required />
          </div>
          <div class="search-field">
            <label>Check-out</label>
            <input type="date" [(ngModel)]="endDate" name="endDate" required />
          </div>
          <div class="search-field search-rooms">
            <label>Habitaciones</label>
            <input type="number" [(ngModel)]="roomsCount" name="roomsCount" min="1" max="10" required />
          </div>
          <button class="btn btn-primary search-btn" type="submit" [disabled]="loading()">
            {{ loading() ? 'Buscando...' : 'Buscar' }}
          </button>
        </form>

        <div class="quick-cities">
          <span>Destinos populares:</span>
          @for (c of popularCities; track c) {
            <button type="button" class="city-pill" [class.active]="city === c" (click)="selectCity(c)">
              {{ c }}
            </button>
          }
        </div>
      </div>
    </section>

    <section class="container results-section">
      @if (error()) {
        <div class="alert alert-error">{{ error() }}</div>
      }

      @if (loading()) {
        <div class="empty-state">Cargando alojamientos disponibles...</div>
      } @else if (hotels().length === 0) {
        <div class="empty-state card">
          <h3>No encontramos hoteles disponibles en "{{ city }}"</h3>
          <p>Prueba otra ciudad como Cancun, CDMX o Guadalajara, o cambia tus fechas.</p>
        </div>
      } @else {
        <div class="results-header">
          <h2>Alojamientos en {{ city }}</h2>
          <span>{{ hotels().length }} resultados disponibles</span>
        </div>
        <div class="hotel-grid">
          @for (item of hotels(); track item.hotel.id) {
            <a
              class="hotel-card card"
              [routerLink]="['/hotels', item.hotel.id]"
              [queryParams]="{ startDate: startDate, endDate: endDate, roomsCount: roomsCount }"
            >
              <div class="hotel-img-wrap">
                <img
                  [src]="item.hotel.photos[0] || 'https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=800&q=80'"
                  [alt]="item.hotel.name"
                />
                <span class="city-badge">{{ item.hotel.city }}</span>
              </div>
              <div class="hotel-body">
                <h3>{{ item.hotel.name }}</h3>
                <p class="hotel-address">{{ item.hotel.contactInfo.address }}</p>
                <div class="amenities-row">
                  @for (a of (item.hotel.amenities || []).slice(0, 3); track a) {
                    <span class="amenity-chip">{{ a }}</span>
                  }
                </div>
                <div class="hotel-footer">
                  <div>
                    <strong class="price">\${{ item.price | number:'1.0-2' }}</strong>
                    <span class="night"> / noche prom.</span>
                  </div>
                  <span class="view-link">Ver detalle →</span>
                </div>
              </div>
            </a>
          }
        </div>
      }
    </section>
  `,
  styles: [`
    .hero {
      background: linear-gradient(135deg, #fff1f2 0%, #ffe4e6 50%, #fdf2f8 100%);
      padding: 40px 0 36px;
      border-bottom: 1px solid var(--border);
    }
    .hero h1 {
      margin: 0 0 8px;
      font-size: clamp(1.6rem, 3.5vw, 2.4rem);
      font-weight: 700;
    }
    .hero p {
      margin: 0 0 24px;
      color: var(--muted);
    }
    .search-bar {
      display: grid;
      grid-template-columns: 1.5fr 1fr 1fr 0.7fr auto;
      gap: 12px;
      background: #fff;
      padding: 14px;
      border-radius: 16px;
      box-shadow: var(--shadow);
      border: 1px solid var(--border);
      align-items: end;
    }
    .search-field {
      display: flex;
      flex-direction: column;
      gap: 4px;
    }
    .search-field label {
      font-size: 0.75rem;
      font-weight: 700;
      text-transform: uppercase;
      color: var(--muted);
    }
    .search-field input {
      border: 1px solid var(--border);
      border-radius: 8px;
      padding: 9px 10px;
      font-size: 0.92rem;
      font-family: inherit;
      width: 100%;
    }
    .search-btn {
      height: 40px;
      padding: 0 24px;
    }
    .quick-cities {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 8px;
      margin-top: 14px;
      font-size: 0.88rem;
      color: var(--muted);
    }
    .city-pill {
      background: #fff;
      border: 1px solid var(--border);
      border-radius: 999px;
      padding: 5px 14px;
      font-size: 0.85rem;
      cursor: pointer;
      font-weight: 500;
    }
    .city-pill.active, .city-pill:hover {
      background: var(--text);
      color: #fff;
      border-color: var(--text);
    }
    .results-section {
      padding: 32px 16px 56px;
    }
    .results-header {
      display: flex;
      justify-content: space-between;
      align-items: baseline;
      flex-wrap: wrap;
      gap: 8px;
      margin-bottom: 20px;
    }
    .results-header h2 {
      margin: 0;
      font-size: 1.35rem;
    }
    .results-header span {
      color: var(--muted);
      font-size: 0.9rem;
    }
    .hotel-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
      gap: 22px;
    }
    .hotel-card {
      padding: 0;
      overflow: hidden;
      display: flex;
      flex-direction: column;
      transition: transform 0.15s ease, box-shadow 0.15s ease;
    }
    .hotel-card:hover {
      transform: translateY(-3px);
      box-shadow: 0 12px 26px rgba(0, 0, 0, 0.12);
    }
    .hotel-img-wrap {
      position: relative;
      height: 195px;
      background: #eee;
    }
    .hotel-img-wrap img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    .city-badge {
      position: absolute;
      top: 12px;
      left: 12px;
      background: rgba(255, 255, 255, 0.94);
      padding: 4px 10px;
      border-radius: 999px;
      font-size: 0.78rem;
      font-weight: 600;
    }
    .hotel-body {
      padding: 16px;
      display: flex;
      flex-direction: column;
      flex: 1;
    }
    .hotel-body h3 {
      margin: 0 0 4px;
      font-size: 1.08rem;
    }
    .hotel-address {
      margin: 0 0 10px;
      color: var(--muted);
      font-size: 0.85rem;
    }
    .amenities-row {
      display: flex;
      flex-wrap: wrap;
      gap: 6px;
      margin-bottom: 14px;
    }
    .amenity-chip {
      background: var(--bg-soft);
      border: 1px solid var(--border);
      border-radius: 6px;
      padding: 2px 8px;
      font-size: 0.75rem;
      color: var(--muted);
    }
    .hotel-footer {
      margin-top: auto;
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 10px;
      border-top: 1px solid #f0f0f0;
    }
    .price {
      font-size: 1.1rem;
    }
    .night {
      font-size: 0.82rem;
      color: var(--muted);
    }
    .view-link {
      font-size: 0.88rem;
      font-weight: 600;
      color: var(--brand);
    }
    .empty-state {
      text-align: center;
      padding: 40px 20px;
      color: var(--muted);
    }
    @media (max-width: 900px) {
      .search-bar {
        grid-template-columns: 1fr 1fr;
      }
      .search-btn {
        grid-column: 1 / -1;
      }
    }
    @media (max-width: 540px) {
      .search-bar {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class HomeComponent implements OnInit {
  private readonly hotelService = inject(HotelService);

  popularCities = ['Cancun', 'CDMX', 'Guadalajara'];
  city = 'Cancun';
  startDate = this.offsetDate(3);
  endDate = this.offsetDate(5);
  roomsCount = 1;

  hotels = signal<HotelPrice[]>([]);
  loading = signal(false);
  error = signal('');

  ngOnInit(): void {
    this.search();
  }

  selectCity(city: string): void {
    this.city = city;
    this.search();
  }

  search(): void {
    this.loading.set(true);
    this.error.set('');
    this.hotelService
      .searchHotels(this.city, this.startDate, this.endDate, this.roomsCount)
      .subscribe({
        next: (res) => {
          this.hotels.set(res.data?.content ?? []);
          this.loading.set(false);
        },
        error: (err) => {
          this.error.set(err.error?.error?.message || 'Error al buscar hoteles');
          this.loading.set(false);
        }
      });
  }

  private offsetDate(days: number): string {
    const d = new Date();
    d.setDate(d.getDate() + days);
    return d.toISOString().split('T')[0];
  }
}
