
import { Component, computed, signal, inject, OnInit } from '@angular/core';
import { Checkout } from '../../checkout/checkout';
import { FoodService } from '../../services/food';
import { OrderService } from '../../services/order';

interface FoodItem {
  id: number;
  name: string;
  category: string;
  type: 'Veg' | 'Non-Veg';
  description: string;
  price: number;
  image: string;
  healthy: boolean;
  available: boolean;
}

@Component({
  selector: 'app-customer-home',
  imports: [Checkout],
  templateUrl: './customer-home.html',
  styleUrl: './customer-home.css'
})
export class CustomerHome implements OnInit {
  private foodService = inject(FoodService);
  private orderService = inject(OrderService);

  ngOnInit() {
    this.loadDatabaseMenu();
    this.checkPaymentReturn();
  }

  showCheckout = signal(false);
  readonly databaseMenu = signal<any[]>([]);
  readonly paymentMessage = signal('');

  checkPaymentReturn(): void {
    const params = new URLSearchParams(window.location.search);
    const payment = params.get('payment');
    const orderId = Number(params.get('orderId'));

    if (!payment || !orderId) return;

    if (payment === 'cancelled') {
      this.paymentMessage.set('Payment was cancelled. You can place the order again.');
      return;
    }

    if (payment === 'success') {
      this.orderService.getPaymentStatus(orderId).subscribe({
        next: status => {
          this.paymentMessage.set(
            status.paymentStatus === 'PAID'
              ? 'Payment confirmed. Your order has been placed.'
              : 'Payment is being confirmed.'
          );
        },
        error: () => {
          this.paymentMessage.set('Unable to confirm payment status.');
        }
      });
    }
  }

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

  readonly selectedCategory = signal('All');
  readonly selectedType = signal('All');
  readonly searchQuery = signal('');
  readonly cart = signal<{ item: FoodItem; quantity: number }[]>([]);

  readonly categories = computed(() => [
    'All',
    ...Array.from(new Set(this.databaseMenu().map(item => item.category)))
  ]);

  readonly filteredMenu = computed(() =>
    this.databaseMenu().filter(item =>
      item.available !== false &&
      item.name?.toLowerCase().includes(this.searchQuery().trim().toLowerCase()) &&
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
