
import { Component, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { AuthService } from '../../services/auth';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.css'
})
export class ResetPassword {

  private authService = inject(AuthService);
  private route = inject(ActivatedRoute);
  private cdr = inject(ChangeDetectorRef);

  token = '';

  newPassword = '';
  confirmPassword = '';

  errorMessage = '';
  successMessage = '';

  loading = false;
  showNewPassword = false;
  showConfirmPassword = false;

  constructor() {
    this.token = this.route.snapshot.queryParamMap.get('token') ?? '';

    if (!this.token) {
      this.errorMessage = 'Invalid reset link. Please request a new password reset link.';
    }
  }

  resetPassword() {

    console.log('RESET BUTTON CLICKED');

    this.errorMessage = '';
    this.successMessage = '';

    if (!this.token) {
      this.errorMessage = 'Reset token is missing. Please use the email link.';
      return;
    }

    if (this.newPassword !== this.confirmPassword) {
      this.errorMessage = 'Passwords do not match.';
      return;
    }

    if (this.newPassword.length < 12) {
      this.errorMessage = 'Password must contain at least 12 characters.';
      return;
    }

    if (this.newPassword.length > 72) {
      this.errorMessage = 'Password must not exceed 72 characters.';
      return;
    }

    this.loading = true;

    console.log('RESET REQUEST STARTED');

    this.authService.resetPassword({
      token: this.token,
      newPassword: this.newPassword
    }).pipe(
      finalize(() => {
        console.log('RESET REQUEST FINISHED');

        this.loading = false;

        this.cdr.detectChanges();

        console.log('LOADING STATUS:', this.loading);
      })
    ).subscribe({

      next: (response) => {
        console.log('RESET SUCCESS:', response);

        this.successMessage = response;
        this.errorMessage = '';

        this.newPassword = '';
        this.confirmPassword = '';
      },

      error: (error: HttpErrorResponse) => {
        console.log('RESET ERROR:', error);

        this.errorMessage =
          typeof error.error === 'string'
            ? error.error
            : error.error?.message || 'Password reset failed. Please request a new reset link.';
      }

    });
  }
}
