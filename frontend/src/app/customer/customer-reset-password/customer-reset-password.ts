import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { CustomerAuthService } from '../../services/customer-auth';

@Component({
  selector: 'app-customer-reset-password',
  imports: [FormsModule, RouterLink],
  templateUrl: './customer-reset-password.html'
})
export class CustomerResetPassword {
  private route = inject(ActivatedRoute);
  private authService = inject(CustomerAuthService);

  token = this.route.snapshot.queryParamMap.get('token') ?? '';
  password = '';
  confirmPassword = '';
  loading = signal(false);
  message = signal('');
  error = signal('');
  showPassword = signal(false);
  showConfirmPassword = signal(false);

  submit(): void {
    this.error.set('');
    this.message.set('');
    if (!this.token) {
      this.error.set('This reset link is invalid.');
      return;
    }
    if (this.password.length < 8 || this.password !== this.confirmPassword) {
      this.error.set('Passwords must match and contain at least 8 characters.');
      return;
    }
    this.loading.set(true);
    this.authService.resetPassword(this.token, this.password).subscribe({
      next: response => {
        this.loading.set(false);
        this.message.set(response);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Invalid or expired reset link.');
      }
    });
  }
}
