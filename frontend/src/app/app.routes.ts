import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { LoginComponent } from './pages/auth/login.component';
import { RegisterComponent } from './pages/auth/register.component';
import { CheckoutComponent } from './pages/checkout/checkout.component';
import { HomeComponent } from './pages/home/home.component';
import { HostDashboardComponent } from './pages/host-dashboard/host-dashboard.component';
import { HotelDetailComponent } from './pages/hotel-detail/hotel-detail.component';
import { MyBookingsComponent } from './pages/my-bookings/my-bookings.component';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'hotels/:id', component: HotelDetailComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'checkout/:id', component: CheckoutComponent, canActivate: [authGuard] },
  { path: 'my-bookings', component: MyBookingsComponent, canActivate: [authGuard] },
  { path: 'host', component: HostDashboardComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: '' }
];
