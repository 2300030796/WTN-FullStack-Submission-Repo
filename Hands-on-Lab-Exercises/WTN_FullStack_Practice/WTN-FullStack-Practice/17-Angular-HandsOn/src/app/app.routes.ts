import { Routes } from '@angular/router';
import { DashboardComponent } from './components/dashboard.component';
import { DirectivesDemoComponent } from './components/directives-demo.component';
import { FormsDemoComponent } from './components/forms-demo.component';

export const routes: Routes = [
  { path: '', component: DashboardComponent },
  { path: 'directives', component: DirectivesDemoComponent },
  { path: 'forms', component: FormsDemoComponent },
  { path: '**', redirectTo: '' }
];
