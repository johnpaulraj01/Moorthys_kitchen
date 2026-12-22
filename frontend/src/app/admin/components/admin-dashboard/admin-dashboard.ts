
import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { StaffService } from '../../../services/staff';


@Component({
  selector: 'app-admin-dashboard',
  imports: [RouterLink],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css'
})
export class AdminDashboard implements OnInit {

  private staffService = inject(StaffService);

  email = sessionStorage.getItem('email') || '';
  role = sessionStorage.getItem('role') || '';

  ngOnInit() {
    this.staffService.getStaff().subscribe({
      next: response => {
        console.log('Staff API Success:', response);
      },
      error: error => {
        console.log('Staff API Error:', error.status);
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
