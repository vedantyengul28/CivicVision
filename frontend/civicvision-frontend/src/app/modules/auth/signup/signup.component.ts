import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../auth.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [FormsModule, CommonModule, RouterModule],
  templateUrl: './signup.component.html',
  styleUrls: ['./signup.component.css']
})
export class SignupComponent {

  registerData = {
    name: '',
    email: '',
    password: '',
    role:'',
    department: ''
  };

  constructor(private authService: AuthService, private router: Router) {}

  onSubmit() {
    if (!this.registerData.name || !this.registerData.email || !this.registerData.password || !this.registerData.role) {
      alert('Please complete all required fields');
      return;
    }
    if (this.registerData.role === 'OFFICER' && !this.registerData.department) {
    alert('Please select a department');
    return;
  }
    this.authService.signup(this.registerData).subscribe({
      next: () => {
        alert('Account created successfully. Please login.');
        this.router.navigate(['/auth/login']);
      },
      error: (err) => alert(err?.error || 'Failed to create account')
    });
  }
}
