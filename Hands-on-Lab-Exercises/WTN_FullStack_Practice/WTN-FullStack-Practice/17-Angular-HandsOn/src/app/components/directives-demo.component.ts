import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';

// Topics 3, 4, 5, 6: Data Binding, @if/@for/@switch, *ngIf/*ngFor/*ngSwitch, ngClass, ngStyle
@Component({
  selector: 'app-directives-demo',
  standalone: true,
  imports: [CommonModule, FormsModule, MatCardModule, MatButtonModule, MatSelectModule, MatFormFieldModule],
  template: `
    <div class="two-col">
      <mat-card>
        <mat-card-header><mat-card-title>Modern Control Flow (&#64;if, &#64;for, &#64;switch)</mat-card-title></mat-card-header>
        <mat-card-content style="margin-top:10px;">
          <button mat-raised-button color="primary" (click)="showList = !showList">Toggle List</button>
          <mat-form-field appearance="outline" style="margin-left:12px;">
            <mat-label>Selected Dept</mat-label>
            <mat-select [(ngModel)]="selectedDept">
              <mat-option value="CSE">CSE</mat-option>
              <mat-option value="ECE">ECE</mat-option>
              <mat-option value="IT">IT</mat-option>
            </mat-select>
          </mat-form-field>

          @switch (selectedDept) {
            @case ('CSE') { <p class="info-banner">CSE: Java, Spring Boot & Microservices Track</p> }
            @case ('ECE') { <p class="info-banner">ECE: Embedded & Full Stack Track</p> }
            @default { <p class="info-banner">IT: Cloud & Frontend Engineering Track</p> }
          }

          @if (showList) {
            <ul>
              @for (item of items; track item.name) {
                <li [ngClass]="item.marks >= 85 ? 'pass-badge' : 'warn-badge'" style="margin:6px 0; display:inline-block; margin-right:8px;">
                  {{ item.name }} - {{ item.marks }}
                </li>
              }
            </ul>
          } @else {
            <p>List hidden using &#64;if / &#64;else.</p>
          }
        </mat-card-content>
      </mat-card>

      <mat-card>
        <mat-card-header><mat-card-title>Classic Directives (*ngIf, *ngFor, *ngSwitch, ngStyle)</mat-card-title></mat-card-header>
        <mat-card-content style="margin-top:10px;">
          <div *ngIf="showList">
            <div *ngFor="let item of items"
                 [ngStyle]="{ 'border-left': item.marks >= 85 ? '4px solid #059669' : '4px solid #d97706', 'padding': '6px 10px', 'margin': '6px 0', 'background': '#f8fafc' }">
              <strong>{{ item.name }}</strong> — {{ item.marks }} marks
            </div>
          </div>

          <div [ngSwitch]="selectedDept" style="margin-top:12px;">
            <span *ngSwitchCase="'CSE'" class="pass-badge">*ngSwitch: Computer Science</span>
            <span *ngSwitchCase="'ECE'" class="warn-badge">*ngSwitch: Electronics</span>
            <span *ngSwitchDefault class="info-banner">*ngSwitch: Information Technology</span>
          </div>
        </mat-card-content>
      </mat-card>
    </div>
  `
})
export class DirectivesDemoComponent {
  showList = true;
  selectedDept = 'CSE';
  items = [
    { name: 'Aarav', marks: 91 },
    { name: 'Priya', marks: 86 },
    { name: 'Rohan', marks: 72 }
  ];
}
