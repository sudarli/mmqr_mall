import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Category, Product } from '../../../shared';

interface ApiProduct {
  id: number;
  categoryId: number;
  categoryName: string;
  name: string;
  description: string;
  priceMmk: number;
  inStock: boolean;
}

// Product images are frontend assets, mapped by product id
// (the product table has no image column).
const PRODUCT_IMAGES: Record<number, string> = {
  1: 'images/products/pubg-uc.jpg',
  2: 'images/products/mlbb-diamonds.jpg',
  3: 'images/products/razer-gold.jpg',
  4: 'images/products/mahar-pin.jpg',
  5: 'images/products/mahar-pin.jpg',
};

/**
 * Catalog Service - Mall
 * Talks to the Spring Boot API on port 8081 (see backend/).
 */
@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly apiBase = 'http://localhost:8081/api';

  constructor(private http: HttpClient) {}

  listCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiBase}/categories`);
  }

  listProducts(search?: string): Observable<Product[]> {
    const params: Record<string, string> = {};
    if (search && search.trim()) {
      params['search'] = search.trim();
    }
    return this.http
      .get<ApiProduct[]>(`${this.apiBase}/products`, { params })
      .pipe(map((list) => list.map((p) => this.toProduct(p))));
  }

  getProduct(id: number): Observable<Product> {
    return this.http
      .get<ApiProduct>(`${this.apiBase}/products/${id}`)
      .pipe(map((p) => this.toProduct(p)));
  }

  private toProduct(p: ApiProduct): Product {
    return { ...p, image: PRODUCT_IMAGES[p.id] ?? '' };
  }
}
