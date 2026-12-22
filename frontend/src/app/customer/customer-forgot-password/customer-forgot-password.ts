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
  error = signal('');

  submit(): void {
    this.loading.set(true);
    this.message.set('');
    this.error.set('');
    this.authService.forgotPassword(this.email.trim()).subscribe({
      next: response => {
        this.loading.set(false);
        this.message.set(response);
      },
      error: error => {
        this.loading.set(false);
        this.error.set(
          error.error?.message || 'Could not send the reset email. Check the SMTP configuration.'
        );
      }
    });
  }
}
