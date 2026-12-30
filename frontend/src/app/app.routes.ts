import { Routes } from '@angular/router';
import { MallComponent, ProductDetailComponent } from './ui';
import { HomeComponent } from './home/home.component';
import { QrComponent } from './qr/qr.component';
import { ConfirmComponent } from './confirm/confirm.component';
import { SuccessComponent } from './success/success.component';

// Combined app: Mall routes + QR payment routes
export const routes: Routes = [
  { path: '', component: MallComponent },
  { path: 'product/:id', component: ProductDetailComponent },
  { path: 'orders/:orderId/confirm', component: ConfirmComponent },
  { path: 'orders/:orderId/qr', component: QrComponent },
  { path: 'orders/:orderId/success', component: SuccessComponent },
  { path: '**', redirectTo: '' },
];
