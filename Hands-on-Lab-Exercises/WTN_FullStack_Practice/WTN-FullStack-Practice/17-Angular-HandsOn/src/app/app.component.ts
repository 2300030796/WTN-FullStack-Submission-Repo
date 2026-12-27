import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, MatToolbarModule, MatButtonModule],
  template: `
    <mat-toolbar color="primary" style="background:#1565c0; color:#fff;">
      <span>WTN Angular Material Student Dashboard</span>
      <span class="spacer"></span>
      <a mat-button class="nav-btn" routerLink="/">Dashboard & CRUD</a>
      <a mat-button class="nav-btn" routerLink="/directives">Directives & Control Flow</a>
      <a mat-button class="nav-btn" routerLink="/forms">Forms & Validation</a>
    </mat-toolbar>
    <div class="container">
      <router-outlet></router-outlet>
    </div>
  `
})
export class AppComponent {}
