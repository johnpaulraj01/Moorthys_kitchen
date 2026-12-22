
import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { StaffService } from '../../../services/staff';
import { OrderResponse, OrderService } from '../../../services/order';


@Component({
  selector: 'app-admin-dashboard',
  imports: [CommonModule, RouterLink],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css'
})
export class AdminDashboard implements OnInit {

  private staffService = inject(StaffService);
  private orderService = inject(OrderService);

  email = sessionStorage.getItem('email') || '';
  role = sessionStorage.getItem('role') || '';
  orders = signal<OrderResponse[]>([]);
  ordersLoading = signal(false);
  ordersError = signal('');

  ngOnInit() {
    this.staffService.getStaff().subscribe({
      next: response => {
        console.log('Staff API Success:', response);
      },
      error: error => {
        console.log('Staff API Error:', error.status);
      }
    });
    this.loadOrders();
  }

  loadOrders(): void {
    this.ordersLoading.set(true);
    this.ordersError.set('');
    this.orderService.getOrders().subscribe({
      next: orders => {
        this.orders.set(orders);
        this.ordersLoading.set(false);
      },
      error: error => {
        this.ordersError.set(error.error?.message || 'Unable to load orders.');
        this.ordersLoading.set(false);
      }
    });
  }

  updateStatus(order: OrderResponse, event: Event): void {
    const status = (event.target as HTMLSelectElement).value;
    this.orderService.updateStatus(order.id, status).subscribe({
      next: updated => {
        this.orders.update(items =>
          items.map(item => item.id === updated.id ? updated : item)
        );
      },
      error: error => {
        this.ordersError.set(error.error?.message || 'Unable to update order status.');
      }
    });
  }

  logout() {
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('email');
    sessionStorage.removeItem('role');

    window.location.href = '/admin/login';
  }
}
