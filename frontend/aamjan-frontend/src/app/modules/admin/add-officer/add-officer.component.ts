import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UserService } from '../../../core/services/user.service';
@Component({
  selector: 'app-add-officer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-officer.component.html',
  styleUrl: './add-officer.component.scss'
})
export class AddOfficerComponent {
  officer = { name: '', email: '', password: '', department: '' };
  departments = ['Public Works', 'Sanitation', 'Water Supply', 'Electricity', 'Health', 'Traffic Management', 'Parks and Recreation'];
  loading = false;
  successMessage = '';
  errorMessage = '';
  constructor(private userService: UserService) {}
  createOfficer(): void {
    this.successMessage = '';
    this.errorMessage = '';
    if (!this.officer.name.trim() || !this.officer.email.trim() || !this.officer.password || !this.officer.department) {
      this.errorMessage = 'Please fill all fields.';
      return;
    }
    if (this.officer.password.length < 6) {
      this.errorMessage = 'Password must contain at least 6 characters.';
      return;
    }
    this.loading = true;
    this.userService.createOfficer({
      name: this.officer.name.trim(),
      email: this.officer.email.trim(),
      password: this.officer.password,
      department: this.officer.department
    }).subscribe({
      next: () => {
        this.successMessage = 'Officer account created successfully.';
        this.officer = { name: '', email: '', password: '', department: '' };
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err.error?.message || err.error?.error || 'Unable to create officer. Check whether this email is already registered.';
        this.loading = false;
      }
    });
  }
}
