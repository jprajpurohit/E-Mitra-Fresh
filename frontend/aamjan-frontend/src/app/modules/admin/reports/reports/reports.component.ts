import { Component, OnInit } from '@angular/core';
import { environment } from '../../../../../environments/environment';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatDialog } from '@angular/material/dialog';
import { GrievanceService } from '../../../../core/services/grievance.service';
import { ReportPreviewComponent } from '../report-preview/report-preview.component';
@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatTooltipModule,
    MatInputModule,
    MatFormFieldModule,
    MatPaginatorModule
  ],
  templateUrl: './reports.component.html',
  styleUrls: ['./reports.component.scss']
})
export class ReportsComponent implements OnInit {
  displayedColumns: string[] = ['id', 'category', 'status', 'date', 'actions'];
  dataSource: any[] = [];
  filteredData: any[] = [];
  selectedMonth = this.getCurrentMonth();
  monthlyReportLoading = false;
  constructor(
    private grievanceService: GrievanceService,
    private dialog: MatDialog,
    private http: HttpClient
  ) {}
  ngOnInit(): void {
    this.loadGrievances();
  }
  private getCurrentMonth(): string {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
  }
  loadGrievances(): void {
    this.grievanceService.getAllGrievances().subscribe({
      next: (data) => {
        this.dataSource = [...data].sort((a: any, b: any) => b.id - a.id);
        this.filteredData = [...this.dataSource];
      },
      error: (err) => console.error('Error loading grievances', err)
    });
  }
  openReportPreview(grievanceId: number): void {
    this.dialog.open(ReportPreviewComponent, {
      width: '850px',
      maxWidth: '95vw',
      maxHeight: '90vh',
      data: { id: grievanceId },
      autoFocus: false
    });
  }
  downloadMonthlyReport(): void {
    if (!this.selectedMonth || this.monthlyReportLoading) {
      return;
    }
    this.monthlyReportLoading = true;
    this.http.get(
      `${environment.apiUrl}/reports/monthly?month=${encodeURIComponent(this.selectedMonth)}`,
      { responseType: 'blob', observe: 'response' }
    ).subscribe({
      next: (response) => {
        const blob = response.body;
        if (!blob || blob.size === 0) {
          window.alert('Report PDF is empty. Please try again.');
          this.monthlyReportLoading = false;
          return;
        }
        const fileUrl = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = fileUrl;
        link.download = `aamjan_monthly_report_${this.selectedMonth}.pdf`;
        document.body.appendChild(link);
        link.click();
        link.remove();
        window.URL.revokeObjectURL(fileUrl);
        this.monthlyReportLoading = false;
      },
      error: (err) => {
        console.error('Monthly report download failed:', err);
        this.monthlyReportLoading = false;
        window.alert(
          err.status === 403
            ? 'You are not authorized to download this report.'
            : 'Monthly report download failed. Check that the backend is running and try again.'
        );
      }
    });
  }
  applyFilter(event: Event): void {
    const filterValue = (event.target as HTMLInputElement).value.trim().toLowerCase();
    this.filteredData = this.dataSource.filter((item: any) =>
      String(item.id ?? '').toLowerCase().includes(filterValue) ||
      String(item.categoryName ?? '').toLowerCase().includes(filterValue) ||
      String(item.status ?? '').toLowerCase().includes(filterValue)
    );
  }
}

