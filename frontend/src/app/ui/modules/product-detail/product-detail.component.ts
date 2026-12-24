import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Product } from '../../../shared';
import { CatalogService } from '../../shared/services/catalog.service';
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

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private catalog: CatalogService,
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
}
