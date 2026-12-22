
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-admin-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './admin-login.html',
  styleUrl: './admin-login.css'
})
export class AdminLogin {

  private authService = inject(AuthService);
  private router = inject(Router);

  email = '';
  password = '';

  errorMessage = signal('');
  isLoading = signal(false);
  showPassword = signal(false);

  onSubmit() {

    this.errorMessage.set('');
    this.isLoading.set(true);

    this.authService.login({
      email: this.email,
      identifier: this.email,
      password: this.password
    }).subscribe({

      next: (response) => {

        sessionStorage.setItem('token', response.token);
        sessionStorage.setItem('email', response.email);
        sessionStorage.setItem('role', response.role);

        this.isLoading.set(false);

        this.router.navigate(['/admin/dashboard']);
      },

      error: () => {
        this.errorMessage.set('Invalid email or password.');
        this.isLoading.set(false);
      }

    });
  }
}
