import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { OrderService, OrderView } from '../core/order.service';
import { MmkPipe } from '../core/mmk.pipe';
import { appConfig } from '../core/app.config';

@Component({
  selector: 'app-confirm',
  standalone: true,
  imports: [CommonModule, MmkPipe],
  templateUrl: './confirm.component.html',
  styleUrls: ['./confirm.component.css'],
})
export class ConfirmComponent implements OnInit {
  order?: OrderView;
  error = '';
  busy = false;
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
        this.order = order;
        if (order.orderStatus === 'PAID' || order.paymentStatus === 'PAID') {
          this.error = 'This order has already been paid.';
        }
      },
      error: () => (this.error = 'Could not load the order. It may not exist yet.'),
    });
  }

  payWithMmqr(): void {
    this.router.navigate(['/orders', this.orderId, 'qr']);
  }

  confirmAndPay(): void {
    this.busy = true;
    this.error = '';
    this.orders.confirm(this.orderId).subscribe({
      next: (order) => {
        this.busy = false;
        this.router.navigate(['/orders', this.orderId, 'success']);
      },
      error: (err) => {
        this.busy = false;
        this.error = err?.error?.message ?? 'Payment failed. Please try again.';
      },
    });
  }

  simulateFailedPayment(): void {
    this.busy = true;
    this.error = '';
    this.orders.confirmWithFailure(this.orderId).subscribe({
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
      next: () => this.backToMall(),
      error: () => this.backToMall(),
    });
  }

  backToMall(): void {
    window.location.href = appConfig.mallAppUrl;
  }
}
