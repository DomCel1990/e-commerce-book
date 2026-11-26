import { httpResource } from '@angular/common/http';
import { Component, signal } from '@angular/core';
import { Product } from '../../shared/models/product';
import { CardProduct } from '../../shared/components/card-product/card-product';
import { form, FormField, required } from '@angular/forms/signals';

interface Description {
  description: string;
}

@Component({
  imports: [CardProduct, FormField],
  selector: 'app-dashboard',
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class Dashboard {
  private readonly baseUrl = 'http://localhost:8080/products';

  productId = signal<number>(1);

  searchModel = signal<Description>({ description: '' });

  searchForm = form(this.searchModel, (schemaPath) => {
    required(schemaPath.description, { message: 'Inserisci una descrizione per la ricerca' });
  });

  activeQuery = signal<string>('');

  productResource = httpResource<Product>(() =>
    this.productId()
      ? {
          url: `${this.baseUrl}/${this.productId()}`,
          method: 'GET',
        }
      : undefined,
  );

  productsResource = httpResource<Product[]>(() => {
    const query = this.activeQuery().trim();

    if (!query) {
      return {
        url: this.baseUrl,
        method: 'GET',
      };
    }

    return {
      url: `${this.baseUrl}/search-ai`,
      method: 'GET',
      params: { description: query },
    };
  });

  selectProduct() {
    this.productId.update((id) => id + 1);
  }

  onSearch(event: Event) {
    event.preventDefault();
    if (this.searchForm().invalid()) return;

    this.activeQuery.set(this.searchModel().description);
  }

  resetSearch() {
    this.searchModel.set({ description: '' });
    this.activeQuery.set('');
  }
}
