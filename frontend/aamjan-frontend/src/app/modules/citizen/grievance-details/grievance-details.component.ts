import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { GrievanceService, Grievance } from '../../../core/services/grievance.service';
@Component({
  selector: 'app-grievance-details',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './grievance-details.component.html',
  styleUrls: ['./grievance-details.component.scss']
})
export class GrievanceDetailsComponent implements OnInit {
  grievance: Grievance | null = null;
  loading = true;
  errorMessage = '';
  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private grievanceService: GrievanceService
  ) {}
  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isInteger(id) || id <= 0) {
      this.errorMessage = 'Invalid grievance ID.';
      this.loading = false;
      return;
    }
    this.grievanceService.getGrievanceById(id).subscribe({
      next: (data) => {
        this.grievance = data;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load grievance details. Please try again.';
        this.loading = false;
      }
    });
  }
  goToComplaints(): void {
    this.router.navigate(['/citizen/my-complaints']);
  }
  getStatusClass(status: string): string {
    return status.toLowerCase().replace(/_/g, '-');
  }
}
