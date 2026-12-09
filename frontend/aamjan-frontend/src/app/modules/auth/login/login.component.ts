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
    password: '',
    role: ''
  };
  constructor(private authService: AuthService, private router: Router) {}
  onSubmit(): void {
    if (!this.loginData.email || !this.loginData.password || !this.loginData.role) {
      alert('Please enter email, password and select your role.');
      return;
    }
    this.authService.login(this.loginData).subscribe({
      next: (response) => {
        let dashboardPath = '';
        if (response.role === 'ADMIN') {
          dashboardPath = '/admin/dashboard';
        } else if (response.role === 'OFFICER') {
          dashboardPath = '/officer/dashboard';
        } else if (response.role === 'CITIZEN') {
          dashboardPath = '/citizen/dashboard';
        } else {
          this.authService.logout();
          alert('Invalid account role.');
          return;
        }
        this.router.navigate([dashboardPath]);
      },
      error: (err) => {
        console.error('Login failed', err);
        alert(err.error?.message || err.message || 'Invalid credentials or selected role.');
      }
    });
  }
}
