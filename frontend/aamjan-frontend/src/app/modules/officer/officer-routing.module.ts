// frontend/aamjan-frontend/src/app/modules/officer/officer-routing.module.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { DashboardComponent } from './dashboard/dashboard.component';
import { AssignedGrievancesComponent } from './assigned-grievances/assigned-grievances.component';
import { OfficerGrievanceDetailsComponent } from './grievance-details/grievance-details.component';

const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'assigned-grievances', component: AssignedGrievancesComponent },
  { path: 'grievance/:id', component: OfficerGrievanceDetailsComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class OfficerRoutingModule { }
