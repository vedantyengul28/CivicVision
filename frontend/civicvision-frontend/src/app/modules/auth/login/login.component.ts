import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../auth.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  loginData = {
    email: '',
    password: ''
  };

  constructor(private authService: AuthService, private router: Router) { }

  onSubmit(): void {
    this.authService.login(this.loginData).subscribe({
      next: (response) => {
        const userRole = response.role;

        let dashboardPath = '';
        if (userRole === 'ADMIN') {
          dashboardPath = '/admin/dashboard';
        } else if (userRole === 'OFFICER') {
          dashboardPath = '/officer/dashboard';
        } else {
          dashboardPath = '/citizen/dashboard';
        }
        
        this.router.navigate([dashboardPath]);
      },
      error: (err) => {
        console.error('Login failed', err);
        if (err.status === 401) {
          alert('Invalid email or password. Use the same credentials you registered with.');
        } else if (err.status === 0) {
          alert('Cannot connect to CivicVision. Make sure the backend is running on port 8080.');
        } else {
          alert(`Login failed (HTTP ${err.status}). Please try again.`);
        }
      }
    });
  }
}