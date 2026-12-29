import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { OrderService, OrderView } from '../core/order.service';
import { MmkPipe } from '../core/mmk.pipe';
import { appConfig } from '../core/app.config';

@Component({
  selector: 'app-success',
  standalone: true,
  imports: [CommonModule, MmkPipe],
  templateUrl: './success.component.html',
  styleUrls: ['./success.component.css'],
})
export class SuccessComponent implements OnInit {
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
        if (order.orderStatus !== 'PAID' && order.paymentStatus !== 'PAID') {
          this.error = 'This order has not been paid yet.';
        }
        this.order = order;
      },
      error: () => (this.error = 'Could not load the order.'),
    });
  }

  backToMall(): void {
    window.location.href = appConfig.mallAppUrl;
  }
}
