import { Component, signal, input } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-checkout',
  imports: [FormsModule],
  templateUrl: './checkout.html',
  styleUrl: './checkout.css'
})
export class Checkout {

  cartItems = input<{ item: any; quantity: number }[]>([]);

cartTotal = input<number>(0);

  customerName = signal('');
  phone = signal('');
  address = signal('');

  orderType = signal('Delivery');
  paymentMethod = signal('COD');

  orderPlaced = signal(false);

  placeOrder() {
  this.orderPlaced.set(true);
}

}