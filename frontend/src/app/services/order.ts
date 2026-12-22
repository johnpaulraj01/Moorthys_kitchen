import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface OrderItemRequest {
  foodId: number;
  quantity: number;
}

export interface PlaceOrderRequest {
  customerId: number;
  customerName: string;
  phone: string;
  address: string;
  orderType: 'Delivery' | 'Takeaway';
  paymentMethod: 'COD' | 'Stripe';
  items: OrderItemRequest[];
}

export interface OrderResponse {
  id: number;
  customerName: string;
  phone: string;
  address: string;
  orderType: string;
  paymentMethod: string;
  status: string;
  paymentStatus: string;
  totalAmount: number;
  checkoutUrl?: string;
  createdAt: string;
  items: Array<{
    id: number;
    foodId: number;
    foodName: string;
    unitPrice: number;
    quantity: number;
    lineTotal: number;
  }>;
}

@Injectable({ providedIn: 'root' })
export class OrderService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api';

  placeOrder(request: PlaceOrderRequest): Observable<OrderResponse> {
    return this.http.post<OrderResponse>(`${this.apiUrl}/orders`, request);
  }

  getOrders(): Observable<OrderResponse[]> {
    return this.http.get<OrderResponse[]>(`${this.apiUrl}/admin/orders`);
  }

  updateStatus(id: number, status: string): Observable<OrderResponse> {
    return this.http.patch<OrderResponse>(
      `${this.apiUrl}/admin/orders/${id}/status`,
      { status }
    );
  }

  getPaymentStatus(id: number): Observable<{ orderId: number; paymentStatus: string }> {
    return this.http.get<{ orderId: number; paymentStatus: string }>(
      `${this.apiUrl}/orders/${id}/payment-status`
    );
  }
}
