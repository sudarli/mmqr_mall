export interface Category {
  id: number;
  name: string;
}

export interface Product {
  id: number;
  categoryId: number;
  categoryName: string;
  name: string;
  description: string;
  priceMmk: number;
  inStock: boolean;
  image: string;
}
