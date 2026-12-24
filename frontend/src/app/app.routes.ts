import { Routes } from '@angular/router';
import { MallComponent, ProductDetailComponent } from './ui';

// Mall week-2 scope: mall page + product details.
// QR payment routes (/pay/qr, /pay/confirm, /pay/success) live in
// the QR app and are intentionally not registered here.
export const routes: Routes = [
  { path: '', component: MallComponent },
  { path: 'product/:id', component: ProductDetailComponent },
  { path: '**', redirectTo: '' },
];
