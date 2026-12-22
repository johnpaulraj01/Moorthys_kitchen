
import { Component, computed, signal, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Checkout } from '../../checkout/checkout';
import { FoodService } from '../../services/food';
import { OrderService } from '../../services/order';
import { CustomerAuthResponse, CustomerAuthService } from '../../services/customer-auth';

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
  imports: [Checkout, FormsModule],
  templateUrl: './customer-home.html',
  styleUrl: './customer-home.css'
})
export class CustomerHome implements OnInit {
  private foodService = inject(FoodService);
  private orderService = inject(OrderService);
  private customerAuth = inject(CustomerAuthService);

  ngOnInit() {
    this.loadDatabaseMenu();
    this.checkPaymentReturn();
  }

  showCheckout = signal(false);
  readonly databaseMenu = signal<any[]>([]);
  readonly paymentMessage = signal('');
  readonly cartFeedback = signal('');
  private cartFeedbackTimer: ReturnType<typeof setTimeout> | null = null;
  readonly authOpen = signal(false);
  readonly authMode = signal<'login' | 'register'>('login');
  readonly customer = signal<CustomerAuthResponse | null>(
    this.readCustomerSession()
  );
  readonly authError = signal('');
  readonly authLoading = signal(false);
  authName = '';
  authEmail = '';
  authPhone = '';
  authPassword = '';
  showAuthPassword = signal(false);

  readCustomerSession(): CustomerAuthResponse | null {
    const value = sessionStorage.getItem('customer');
    return value ? JSON.parse(value) : null;
  }

  openAuth(mode: 'login' | 'register'): void {
    this.authMode.set(mode);
    this.authOpen.set(true);
    this.authError.set('');
  }

  logoutCustomer(): void {
    sessionStorage.removeItem('customer');
    this.customer.set(null);
  }

  submitCustomerAuth(): void {
    this.authError.set('');
    this.authLoading.set(true);

    if (this.authMode() === 'register') {
      this.customerAuth.register({
        name: this.authName,
        email: this.authEmail,
        phone: this.authPhone,
        password: this.authPassword
      }).subscribe({
        next: customer => this.finishCustomerAuth(customer),
        error: error => this.finishCustomerAuthError(error)
      });
    } else {
      this.customerAuth.login(this.authEmail, this.authPassword).subscribe({
        next: customer => this.finishCustomerAuth(customer),
        error: error => this.finishCustomerAuthError(error)
      });
    }
  }

  private finishCustomerAuth(customer: CustomerAuthResponse): void {
    sessionStorage.setItem('customer', JSON.stringify(customer));
    this.customer.set(customer);
    this.authLoading.set(false);
    this.authOpen.set(false);
  }

  private finishCustomerAuthError(error: any): void {
    this.authLoading.set(false);
    this.authError.set(
      error.error?.message || 'Unable to complete account authentication.'
    );
  }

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
    this.cartFeedback.set(`${item.name} added to cart`);
    if (this.cartFeedbackTimer) clearTimeout(this.cartFeedbackTimer);
    this.cartFeedbackTimer = setTimeout(() => {
      this.cartFeedback.set('');
      this.cartFeedbackTimer = null;
    }, 2200);
  }

  isInCart(itemId: number): boolean {
    return this.cart().some(entry => entry.item.id === itemId);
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
