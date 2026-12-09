import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../auth/auth.service';
import { GrievanceService, Grievance } from '../../../core/services/grievance.service';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { RouterModule } from '@angular/router';
@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatButtonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  today: Date = new Date();
  grievances: Grievance[] = [];
  loading = true;
  errorMessage = '';
  constructor(
    private authService: AuthService,
    private grievanceService: GrievanceService
  ) {}
  ngOnInit(): void {
    this.loadMyGrievances();
  }
  loadMyGrievances(): void {
    this.loading = true;
    this.errorMessage = '';
    this.grievanceService.getMyGrievances().subscribe({
      next: (data) => {
        this.grievances = Array.isArray(data) ? data : [];
        this.loading = false;
      },
      error: (err) => {
        console.error('Failed to load citizen grievances', err);
        this.errorMessage = 'Unable to load your complaints. Please try again.';
        this.loading = false;
      }
    });
  }
  get totalReports(): number {
    return this.grievances.length;
  }
  get resolvedCount(): number {
    return this.grievances.filter(g => g.status === 'RESOLVED').length;
  }
  get pendingCount(): number {
    return this.grievances.filter(
      g => g.status !== 'RESOLVED' && g.status !== 'REJECTED'
    ).length;
  }
  get recentGrievances(): Grievance[] {
    return [...this.grievances]
      .sort((a, b) => {
        const dateA = a.createdAt ? new Date(a.createdAt).getTime() : 0;
        const dateB = b.createdAt ? new Date(b.createdAt).getTime() : 0;
        return dateB - dateA;
      })
      .slice(0, 5);
  }
  get citizenName(): string {
    return this.authService.getName() || 'Citizen';
  }
  statusLabel(status: string): string {
    return status.replace(/_/g, ' ');
  }
  statusIcon(status: string): string {
    if (status === 'RESOLVED') return 'check';
    if (status === 'REJECTED') return 'cancel';
    if (status === 'IN_PROGRESS') return 'sync';
    return 'schedule';
  }
  logout(): void {
    this.authService.logout();
  }
}
