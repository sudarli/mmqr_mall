import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CreateOrderRequest {
  productId: number;
  email: string;
  country: string;
  termsAccepted: boolean;
}

export interface CustomerOrder {
  id: number;
  status: string;
  email: string;
  country: string;
  amountMmk: number;
  termsAccepted: boolean;
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly apiBase = 'http://localhost:8081/api';

  constructor(private http: HttpClient) {}

  createOrder(req: CreateOrderRequest): Observable<CustomerOrder> {
    return this.http.post<CustomerOrder>(`${this.apiBase}/orders`, req);
  }
}
