import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { OrderService, OrderView } from '../core/order.service';
import { MmkPipe } from '../core/mmk.pipe';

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

  cancel(): void {
    this.orders.cancel(this.orderId).subscribe({
      next: () => this.router.navigate(['/']),
      error: () => this.router.navigate(['/']),
    });
  }
}
