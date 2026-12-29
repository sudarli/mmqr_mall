import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// Routes owned by mall's screens (Mall/tryhelping/frontend):
//   ''            -> mall page (Back to Mall target)
//   'product/:id' -> product details page (Cancel target)
export const MALL_ROUTE = '/';
export const productRoute = (productId: number) => `/product/${productId}`;

export interface PinRecord {
  channel: string;
  pinCode: string;
  status: string;
}

export interface OrderView {
  orderId: number;
  productId: number;
  productName: string;
  amountMmk: number;
  email: string;
  country: string;
  orderStatus: string;
  paymentStatus?: string;
  qrPayload?: string;
  paidAt?: string;
  pins: PinRecord[];
}

@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly base = '/api/orders';

  constructor(private http: HttpClient) {}

  getOrder(orderId: number): Observable<OrderView> {
    return this.http.get<OrderView>(`${this.base}/${orderId}`);
  }

  /** PNG URL for the dynamic MMQR code. Cache-bust so each visit gets a fresh QR. */
  qrImageUrl(orderId: number): string {
    return `${this.base}/${orderId}/qr?_=${Date.now()}`;
  }

  confirm(orderId: number): Observable<OrderView> {
    return this.http.post<OrderView>(`${this.base}/${orderId}/payment/confirm`, {});
  }

  confirmWithFailure(orderId: number): Observable<OrderView> {
    return this.http.post<OrderView>(`${this.base}/${orderId}/payment/confirm?simulateFailure=true`, {});
  }

  fail(orderId: number): Observable<unknown> {
    return this.http.post(`${this.base}/${orderId}/payment/fail`, {});
  }

  cancel(orderId: number): Observable<unknown> {
    return this.http.post(`${this.base}/${orderId}/payment/cancel`, {});
  }
}
