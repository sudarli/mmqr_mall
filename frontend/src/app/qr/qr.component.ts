import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { OrderService, OrderView } from '../core/order.service';
import { MmkPipe } from '../core/mmk.pipe';

@Component({
  selector: 'app-qr',
  standalone: true,
  imports: [CommonModule, MmkPipe],
  templateUrl: './qr.component.html',
  styleUrls: ['./qr.component.css'],
})
export class QrComponent implements OnInit {
  order?: OrderView;
  qrUrl = '';
  busy = false;
  error = '';
  paid = false;
  failed = false;
  private orderId = 0;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private orders: OrderService,
  ) {}

  ngOnInit(): void {
    this.orderId = Number(this.route.snapshot.paramMap.get('orderId'));
    this.orders.getOrder(this.orderId).subscribe({
      next: (order) => {
        if (order.orderStatus === 'PAID' || order.paymentStatus === 'PAID') {
          this.paid = true;
          this.order = order;
          return;
        }
        this.order = order;
        this.qrUrl = this.orders.qrImageUrl(this.orderId);
      },
      error: () => (this.error = 'Could not load the order. It may not exist yet.'),
    });
  }

  /** Simulates the wallet app confirming the scanned payment. */
  confirmPayment(): void {
    this.busy = true;
    this.error = '';
    this.orders.confirm(this.orderId).subscribe({
      next: () => {
        this.busy = false;
        this.paid = true;
      },
      error: (err) => {
        this.busy = false;
        this.error = err?.error?.message ?? 'Payment failed. Please try again.';
      },
    });
  }

  simulateFailure(): void {
    this.busy = true;
    this.error = '';
    this.orders.fail(this.orderId).subscribe({
      next: () => {
        this.busy = false;
        this.failed = true;
      },
      error: () => {
        this.busy = false;
        this.failed = true;
      },
    });
  }

  cancel(): void {
    this.orders.cancel(this.orderId).subscribe({
      next: () => this.router.navigate(['/']),
      error: () => this.router.navigate(['/']),
    });
  }

  onQrError(): void {
    this.error = 'QR code unavailable — this order may already be paid.';
  }
}
