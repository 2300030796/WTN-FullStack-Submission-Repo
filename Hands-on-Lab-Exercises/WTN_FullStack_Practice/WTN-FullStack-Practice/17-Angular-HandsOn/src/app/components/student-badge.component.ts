import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { Student } from '../services/student.service';
import { GradePipe } from '../pipes/grade.pipe';

// Topic 8 & 9: Parent-Child (@Input / @Output) + Lifecycle Hooks (OnInit, OnChanges, OnDestroy)
@Component({
  selector: 'app-student-badge',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatButtonModule, GradePipe],
  template: `
    <mat-card style="margin-bottom: 12px; border-left: 4px solid #1565c0;">
      <mat-card-content style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:8px;">
        <div>
          <strong>{{ student.studentName | uppercase }}</strong>
          <span style="color:#64748b; margin-left:8px;">({{ student.department }})</span>
          <div style="font-size:13px; color:#475569;">
            Marks: {{ student.marks | number:'1.1-1' }} | Grade:
            <span [ngClass]="student.marks >= 85 ? 'pass-badge' : (student.marks >= 60 ? 'warn-badge' : 'fail-badge')">
              {{ student.marks | grade }}
            </span>
          </div>
        </div>
        <button mat-stroked-button color="primary" (click)="selected.emit(student)">Select Student</button>
      </mat-card-content>
    </mat-card>
  `
})
export class StudentBadgeComponent implements OnInit, OnChanges, OnDestroy {
  @Input({ required: true }) student!: Student;
  @Output() selected = new EventEmitter<Student>();

  ngOnInit(): void {
    console.log('[Lifecycle] StudentBadgeComponent initialized:', this.student?.studentName);
  }
  ngOnChanges(changes: SimpleChanges): void {
    if (changes['student']) {
      console.log('[Lifecycle] StudentBadgeComponent input changed');
    }
  }
  ngOnDestroy(): void {
    console.log('[Lifecycle] StudentBadgeComponent destroyed');
  }
}
