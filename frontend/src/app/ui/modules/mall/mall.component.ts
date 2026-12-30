import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Product } from '../../../shared';
import { CatalogService } from '../../shared/services/catalog.service';
import { MmkPipe } from '../../shared/pipes/mmk.pipe';

@Component({
  selector: 'app-mall',
  standalone: true,
  imports: [CommonModule, FormsModule, MmkPipe],
  templateUrl: './mall.component.html',
  styleUrls: ['./mall.component.css'],
})
export class MallComponent implements OnInit {
  search = '';
  products: Product[] = [];
  gamePins: Product[] = [];
  maharPins: Product[] = [];
  loadError = '';

  constructor(private catalog: CatalogService, private router: Router) {}

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.catalog.listProducts(this.search).subscribe({
      next: (list) => {
        this.loadError = '';
        this.products = list;
        this.gamePins = list.filter((p) => p.categoryName === 'Game Pin');
        this.maharPins = list.filter((p) => p.categoryName === 'Mahar Pin');
      },
      error: () => {
        this.loadError = 'Could not load products. Is the backend running on port 8081?';
      },
    });
  }

  onSearch(): void {
    this.reload();
  }

  buyNow(product: Product): void {
    if (product.inStock) {
      this.router.navigate(['/product', product.id]);
    }
  }
}
