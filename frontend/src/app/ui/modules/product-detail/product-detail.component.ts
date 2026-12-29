import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Product } from '../../../shared';
import { CatalogService } from '../../shared/services/catalog.service';
import { OrderService } from '../../shared/services/order.service';
import { MmkPipe } from '../../shared/pipes/mmk.pipe';

const COUNTRIES = ['Myanmar', 'Thailand', 'Singapore', 'Malaysia'];

@Component({
  selector: 'app-product-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, MmkPipe],
  templateUrl: './product-detail.component.html',
  styleUrls: ['./product-detail.component.css'],
})
export class ProductDetailComponent implements OnInit {
  product: Product | null = null;
  notFound = false;

  country = 'Myanmar';
  countries = COUNTRIES;
  paymentMethod = 'MMQR';
  termsAccepted = false;

  showEmailModal = false;
  emailInput = '';
  emailError = '';
  isSubmitting = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private catalog: CatalogService,
    private orderService: OrderService,
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.catalog.getProduct(id).subscribe({
      next: (p) => (this.product = p),
      error: () => (this.notFound = true),
    });
  }

  backToMall(): void {
    this.router.navigate(['/']);
  }

  openEmailModal(): void {
    this.showEmailModal = true;
    this.emailInput = '';
    this.emailError = '';
  }

  closeEmailModal(): void {
    this.showEmailModal = false;
    this.emailInput = '';
    this.emailError = '';
  }

  private validateEmail(email: string): boolean {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
  }

  submitEmail(): void {
    if (this.isSubmitting) {
      return;
    }

    const email = this.emailInput.trim();

    if (!email) {
      this.emailError = 'Email is required.';
      return;
    }

    if (!this.validateEmail(email)) {
      this.emailError = 'Please enter a valid email address.';
      return;
    }

    this.emailError = '';
    this.isSubmitting = true;

    if (!this.product) {
      return;
    }

    this.orderService.createOrder({
      productId: this.product.id,
      email: email,
      country: this.country,
      termsAccepted: this.termsAccepted,
    }).subscribe({
      next: (order) => {
        this.isSubmitting = false;
        this.closeEmailModal();
        window.location.href = `http://localhost:8080/orders/${order.id}/confirm`;
      },
      error: (err) => {
        this.isSubmitting = false;
        if (err.status === 400) {
          this.emailError = err.error?.message || 'Invalid request. Please check your input.';
        } else if (err.status === 409) {
          this.emailError = err.error?.message || 'Product is out of stock.';
        } else {
          this.emailError = 'An error occurred. Please try again.';
        }
      },
    });
  }
}
