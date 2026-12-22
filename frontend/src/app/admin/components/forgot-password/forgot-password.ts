import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-forgot-password',
  imports: [FormsModule, RouterLink],
  templateUrl: './forgot-password.html'
})
export class ForgotPassword {
  private authService = inject(AuthService);

  email = '';
  loading = signal(false);
  message = signal('');
  error = signal('');

  submit(): void {
    if (!this.email.trim()) {
      this.error.set('Enter your admin email address.');
      return;
    }

    this.loading.set(true);
    this.error.set('');
    this.message.set('');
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
