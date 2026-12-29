import { Routes } from '@angular/router';
import { HomeComponent } from './home/home.component';
import { QrComponent } from './qr/qr.component';
import { ConfirmComponent } from './confirm/confirm.component';
import { SuccessComponent } from './success/success.component';

// Mall owns the mall and product pages in their own app
// (Mall/tryhelping/frontend): '' is the mall, 'product/:id' is details.
// Week-2 scope here: confirm screen + QR screen against a draft order.
// Week 3+ adds success/failed pages and the PIN record display.
export const routes: Routes = [
  { path: 'orders/:orderId/confirm', component: ConfirmComponent },
  { path: 'orders/:orderId/qr', component: QrComponent },
  { path: 'orders/:orderId/success', component: SuccessComponent },
  { path: '', component: HomeComponent },
  { path: '**', redirectTo: '' },
];
