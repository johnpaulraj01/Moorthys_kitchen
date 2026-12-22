import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CustomerAuthService } from '../../services/customer-auth';

@Component({
  selector: 'app-customer-forgot-password',
  imports: [FormsModule, RouterLink],
  templateUrl: './customer-forgot-password.html'
})
export class CustomerForgotPassword {
  private authService = inject(CustomerAuthService);
  email = '';
  loading = signal(false);
  message = signal('');

  submit(): void {
    this.loading.set(true);
    this.message.set('');
    this.authService.forgotPassword(this.email.trim()).subscribe({
      next: response => {
        this.loading.set(false);
        this.message.set(response);
      },
      error: () => {
        this.loading.set(false);
        this.message.set('If the account exists, a password reset link will be sent.');
      }
    });
  }
}
