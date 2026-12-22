
import { Component, computed, signal, inject, OnInit } from '@angular/core';
import { Checkout } from '../../checkout/checkout';
import { FoodService } from '../../services/food';

interface FoodItem {
  id: number;
  name: string;
  category: string;
  type: 'Veg' | 'Non-Veg';
  description: string;
  price: number;
  image: string;
  healthy: boolean;
}

@Component({
  selector: 'app-customer-home',
  imports: [Checkout],
  templateUrl: './customer-home.html',
  styleUrl: './customer-home.css'
})
export class CustomerHome implements OnInit {
  private foodService = inject(FoodService);

  ngOnInit() {
    this.loadDatabaseMenu();
  }

  showCheckout = signal(false);
  readonly databaseMenu = signal<any[]>([]);

  loadDatabaseMenu() {
    this.foodService.getAllFoodItems().subscribe({
      next: (data) => {
        this.databaseMenu.set(data);
        console.log('Database Menu:', data);
      },
      error: (error) => {
        console.error('Failed to load menu:', error);
      }
    });
  }

  readonly categories = [
    'All',
    'Idli',
    'Dosa',
    'Chapati',
    'Fried Rice',
    'Pasta'
  ];

  readonly selectedCategory = signal('All');
  readonly selectedType = signal('All');
  readonly cart = signal<{ item: FoodItem; quantity: number }[]>([]);

  readonly menu: FoodItem[] = [
    {
      id: 1, name: 'Classic Idli', category: 'Idli', type: 'Veg',
      description: 'Soft idli, a South Indian favourite.',
      price: 40,
      image: 'https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=600&q=80',
      healthy: false
    },
    {
      id: 2, name: 'Millet Idli', category: 'Idli', type: 'Veg',
      description: 'A millet-based alternative.', price: 60,
      image: 'https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=600&q=80',
      healthy: true
    },
    {
      id: 3, name: 'Classic Dosa', category: 'Dosa', type: 'Veg',
      description: 'Golden, crispy South Indian dosa.', price: 60,
      image: 'https://images.unsplash.com/photo-1668236543090-82eba5ee5976?auto=format&fit=crop&w=600&q=80',
      healthy: false
    },
    {
      id: 4, name: 'Millet Dosa', category: 'Dosa', type: 'Veg',
      description: 'A wholesome millet dosa option.', price: 80,
      image: 'https://images.unsplash.com/photo-1668236543090-82eba5ee5976?auto=format&fit=crop&w=600&q=80',
      healthy: true
    },
    {
      id: 5, name: 'Multigrain Chapati', category: 'Chapati', type: 'Veg',
      description: 'Chapati made with mixed grains.', price: 60,
      image: 'https://images.unsplash.com/photo-1565557623262-b51c2513a641?auto=format&fit=crop&w=600&q=80',
      healthy: true
    },
    {
      id: 6, name: 'Veg Fried Rice', category: 'Fried Rice', type: 'Veg',
      description: 'Rice tossed with vegetables.', price: 100,
      image: 'https://images.unsplash.com/photo-1603133872878-684f208fb84b?auto=format&fit=crop&w=600&q=80',
      healthy: false
    },
    {
      id: 7, name: 'Millet Fried Rice', category: 'Fried Rice', type: 'Veg',
      description: 'A millet-based rice alternative.', price: 130,
      image: 'https://images.unsplash.com/photo-1603133872878-684f208fb84b?auto=format&fit=crop&w=600&q=80',
      healthy: true
    },
    {
      id: 8, name: 'Chicken Fried Rice', category: 'Fried Rice', type: 'Non-Veg',
      description: 'Fried rice with chicken.', price: 150,
      image: 'https://images.unsplash.com/photo-1603133872878-684f208fb84b?auto=format&fit=crop&w=600&q=80',
      healthy: false
    },
    {
      id: 9, name: 'Red Sauce Pasta', category: 'Pasta', type: 'Veg',
      description: 'Pasta with tomato-based sauce.', price: 120,
      image: 'https://images.unsplash.com/photo-1473093295043-cdd812d0e601?auto=format&fit=crop&w=600&q=80',
      healthy: false
    },
    {
      id: 10, name: 'White Sauce Pasta', category: 'Pasta', type: 'Veg',
      description: 'Creamy white sauce pasta.', price: 140,
      image: 'https://images.unsplash.com/photo-1473093295043-cdd812d0e601?auto=format&fit=crop&w=600&q=80',
      healthy: false
    },
    {
      id: 11, name: 'Chicken Pasta', category: 'Pasta', type: 'Non-Veg',
      description: 'Pasta with chicken.', price: 170,
      image: 'https://images.unsplash.com/photo-1473093295043-cdd812d0e601?auto=format&fit=crop&w=600&q=80',
      healthy: false
    }
  ];

  readonly filteredMenu = computed(() =>
    this.menu.filter(item =>
      (this.selectedCategory() === 'All' ||
        item.category === this.selectedCategory()) &&
      (this.selectedType() === 'All' ||
        item.type === this.selectedType())
    )
  );

  readonly cartCount = computed(() =>
    this.cart().reduce((total, entry) => total + entry.quantity, 0)
  );

  readonly cartTotal = computed(() =>
    this.cart().reduce(
      (total, entry) => total + entry.item.price * entry.quantity,
      0
    )
  );

  selectCategory(category: string) {
    this.selectedCategory.set(category);
  }

  selectType(type: string) {
    this.selectedType.set(type);
  }

  addToCart(item: FoodItem) {
    this.cart.update(current => {
      const existing = current.find(entry => entry.item.id === item.id);

      if (existing) {
        return current.map(entry =>
          entry.item.id === item.id
            ? { ...entry, quantity: entry.quantity + 1 }
            : entry
        );
      }

      return [...current, { item, quantity: 1 }];
    });
  }

  changeQuantity(id: number, change: number) {
    this.cart.update(current =>
      current
        .map(entry =>
          entry.item.id === id
            ? { ...entry, quantity: entry.quantity + change }
            : entry
        )
        .filter(entry => entry.quantity > 0)
    );
  }
}
