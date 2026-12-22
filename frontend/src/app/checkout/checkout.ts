import { Component, inject, signal, input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { OrderService } from '../services/order';

@Component({
  selector: 'app-checkout',
  imports: [FormsModule],
  templateUrl: './checkout.html',
  styleUrl: './checkout.css'
})
export class Checkout {
  private orderService = inject(OrderService);

  cartItems = input<{ item: any; quantity: number }[]>([]);

cartTotal = input<number>(0);

  customerName = signal('');
  phone = signal('');
  address = signal('');

  orderType = signal('Delivery');
  paymentMethod = signal('COD');

  orderPlaced = signal(false);
  placingOrder = signal(false);
  orderError = signal('');
  placedOrderId = signal<number | null>(null);

  constructor() {
    const stored = sessionStorage.getItem('customer');
    if (stored) {
      const customer = JSON.parse(stored);
      this.customerName.set(customer.name || '');
      this.phone.set(customer.phone || '');
    }
  }

  placeOrder() {
    if (this.placingOrder()) return;

    const stored = sessionStorage.getItem('customer');
    if (!stored) {
      this.orderError.set('Sign in before placing an order.');
      return;
    }
    const customer = JSON.parse(stored);
    if (!customer.id) {
      this.orderError.set('Sign in before placing an order.');
      return;
    }

    this.orderError.set('');
    this.placingOrder.set(true);

    const request = {
      customerId: customer.id,
      customerName: this.customerName().trim(),
      phone: this.phone().trim(),
      address: this.orderType() === 'Delivery' ? this.address().trim() : '',
      orderType: this.orderType() as 'Delivery' | 'Takeaway',
      paymentMethod: this.paymentMethod() === 'Online' ? 'Stripe' as const : 'COD' as const,
      items: this.cartItems().map(entry => ({
        foodId: entry.item.id,
        quantity: entry.quantity
      }))
    };

    this.orderService.placeOrder(request).subscribe({
      next: response => {
        this.placingOrder.set(false);
        this.placedOrderId.set(response.id);

        if (response.checkoutUrl) {
          window.location.href = response.checkoutUrl;
        } else {
          this.orderPlaced.set(true);
        }
      },
      error: error => {
        this.placingOrder.set(false);
        this.orderError.set(
          error.error?.message || 'Unable to place your order. Please try again.'
        );
      }
    });
  }

}