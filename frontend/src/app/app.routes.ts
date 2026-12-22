
import { Routes } from '@angular/router';
import { AdminLogin } from './admin/components/admin-login/admin-login';
import { AdminDashboard } from './admin/components/admin-dashboard/admin-dashboard';
import { ResetPassword } from './admin/components/reset-password/reset-password';
import { MenuManagement } from './admin/components/menu-management/menu-management';
import { CustomerHome } from './customer/customer-home/customer-home';
import { ForgotPassword } from './admin/components/forgot-password/forgot-password';
import { CustomerForgotPassword } from './customer/customer-forgot-password/customer-forgot-password';
import { CustomerResetPassword } from './customer/customer-reset-password/customer-reset-password';
import { authGuard } from './admin/guards/auth.guard';

export const routes: Routes = [
 { path: '', component: CustomerHome, pathMatch: 'full' },

  {
    path: 'admin',
    children: [
      { path: 'login', component: AdminLogin },
      { path: 'forgot-password', component: ForgotPassword },
      { path: 'reset-password', component: ResetPassword },

      {
        path: 'dashboard',
        component: AdminDashboard,
        canActivate: [authGuard]
      },

      {
        path: 'menu-management',
        component: MenuManagement,
        canActivate: [authGuard]
      }
    ]
  },
  { path: 'customer/forgot-password', component: CustomerForgotPassword },
  { path: 'customer/reset-password', component: CustomerResetPassword },

  { path: '**', redirectTo: '' }
];
