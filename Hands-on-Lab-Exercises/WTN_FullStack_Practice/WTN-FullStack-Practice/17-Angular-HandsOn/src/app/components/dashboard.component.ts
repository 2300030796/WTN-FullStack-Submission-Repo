import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { Student, StudentService } from '../services/student.service';
import { GradePipe } from '../pipes/grade.pipe';
import { StudentBadgeComponent } from './student-badge.component';

// Topics 17, 18, 19: Angular Material Student Management Dashboard + Spring Boot CRUD
@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule, FormsModule, MatCardModule, MatButtonModule,
    MatTableModule, MatInputModule, MatFormFieldModule, MatSelectModule, MatIconModule,
    GradePipe, StudentBadgeComponent
  ],
  template: `
    <div class="kpi-grid">
      <mat-card><mat-card-content><div>Total Students</div><h2>{{ students.length }}</h2></mat-card-content></mat-card>
      <mat-card><mat-card-content><div>Average Marks</div><h2>{{ avgMarks | number:'1.1-2' }}</h2></mat-card-content></mat-card>
      <mat-card><mat-card-content><div>Top Scorer</div><h2>{{ topStudent }}</h2></mat-card-content></mat-card>
      <mat-card><mat-card-content><div>Today</div><h2>{{ today | date:'mediumDate' }}</h2></mat-card-content></mat-card>
    </div>

    @if (error) {
      <div class="error-banner">{{ error }}</div>
    }
    @if (statusMsg) {
      <div class="info-banner">{{ statusMsg }}</div>
    }

    <mat-card style="margin-bottom: 18px;">
      <mat-card-header><mat-card-title>{{ editingId ? 'Edit Student #' + editingId : 'Add Student (Spring Boot API)' }}</mat-card-title></mat-card-header>
      <mat-card-content style="margin-top: 12px;">
        <div class="kpi-grid" style="margin-bottom: 0;">
          <mat-form-field appearance="outline">
            <mat-label>Student Name</mat-label>
            <input matInput [(ngModel)]="form.studentName" placeholder="Aarav Sharma">
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Department</mat-label>
            <mat-select [(ngModel)]="form.department">
              <mat-option value="CSE">CSE</mat-option>
              <mat-option value="ECE">ECE</mat-option>
              <mat-option value="IT">IT</mat-option>
              <mat-option value="MECH">MECH</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Email</mat-label>
            <input matInput type="email" [(ngModel)]="form.email" placeholder="student@wtn.edu">
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Marks (0-100)</mat-label>
            <input matInput type="number" [(ngModel)]="form.marks">
          </mat-form-field>
        </div>
        <button mat-flat-button color="primary" (click)="saveStudent()">
          {{ editingId ? 'Update Student' : 'Save Student' }}
        </button>
        @if (editingId) {
          <button mat-stroked-button style="margin-left:8px;" (click)="resetForm()">Cancel</button>
        }
      </mat-card-content>
    </mat-card>

    <mat-card style="margin-bottom: 18px;">
      <mat-card-header><mat-card-title>Students Directory (Angular Material Table)</mat-card-title></mat-card-header>
      <mat-card-content>
        <table mat-table [dataSource]="students" style="width:100%;">
          <ng-container matColumnDef="id"><th mat-header-cell *matHeaderCellDef>ID</th><td mat-cell *matCellDef="let s">{{ s.studentId }}</td></ng-container>
          <ng-container matColumnDef="name"><th mat-header-cell *matHeaderCellDef>Name</th><td mat-cell *matCellDef="let s">{{ s.studentName }}</td></ng-container>
          <ng-container matColumnDef="dept"><th mat-header-cell *matHeaderCellDef>Dept</th><td mat-cell *matCellDef="let s">{{ s.department }}</td></ng-container>
          <ng-container matColumnDef="email"><th mat-header-cell *matHeaderCellDef>Email</th><td mat-cell *matCellDef="let s">{{ s.email }}</td></ng-container>
          <ng-container matColumnDef="marks"><th mat-header-cell *matHeaderCellDef>Marks</th><td mat-cell *matCellDef="let s">{{ s.marks }} ({{ s.marks | grade }})</td></ng-container>
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef>Actions</th>
            <td mat-cell *matCellDef="let s">
              <button mat-button color="primary" (click)="editStudent(s)">Edit</button>
              <button mat-button color="warn" (click)="deleteStudent(s.studentId!)">Delete</button>
            </td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr mat-row *matRowDef="let row; columns: displayedColumns;"></tr>
        </table>
      </mat-card-content>
    </mat-card>

    @if (students.length > 0) {
      <mat-card>
        <mat-card-header><mat-card-title>&#64;Input / &#64;Output Child Component Preview</mat-card-title></mat-card-header>
        <mat-card-content style="margin-top:10px;">
          @for (s of students.slice(0, 2); track s.studentId) {
            <app-student-badge [student]="s" (selected)="onSelect($event)"></app-student-badge>
          }
          @if (selectedStudent) {
            <div class="info-banner">Selected via &#64;Output: <strong>{{ selectedStudent.studentName }}</strong> ({{ selectedStudent.email }})</div>
          }
        </mat-card-content>
      </mat-card>
    }
  `
})
export class DashboardComponent implements OnInit {
  students: Student[] = [];
  displayedColumns = ['id', 'name', 'dept', 'email', 'marks', 'actions'];
  form: Student = { studentName: '', department: 'CSE', email: '', marks: 80 };
  editingId: number | null = null;
  selectedStudent: Student | null = null;
  today = new Date();
  error = '';
  statusMsg = '';

  constructor(private studentService: StudentService) {}

  ngOnInit(): void {
    this.loadStudents();
  }

  get avgMarks(): number {
    if (!this.students.length) return 0;
    return this.students.reduce((sum, s) => sum + s.marks, 0) / this.students.length;
  }

  get topStudent(): string {
    if (!this.students.length) return '-';
    return [...this.students].sort((a, b) => b.marks - a.marks)[0].studentName;
  }

  loadStudents(): void {
    this.error = '';
    this.studentService.getAll().subscribe({
      next: (data) => (this.students = data),
      error: (err) => (this.error = `Could not reach Spring Boot API at http://localhost:8096/students (${err.message}). Start Exercise 06 Swagger API.`)
    });
  }

  saveStudent(): void {
    this.error = '';
    this.statusMsg = '';
    const op = this.editingId
      ? this.studentService.update(this.editingId, this.form)
      : this.studentService.create(this.form);
    op.subscribe({
      next: () => {
        this.statusMsg = this.editingId ? 'Student updated!' : 'Student created!';
        this.resetForm();
        this.loadStudents();
      },
      error: (err) => (this.error = err.message)
    });
  }

  editStudent(s: Student): void {
    this.editingId = s.studentId ?? null;
    this.form = { ...s };
  }

  deleteStudent(id: number): void {
    this.studentService.delete(id).subscribe({
      next: () => {
        this.statusMsg = `Deleted student #${id}`;
        this.loadStudents();
      },
      error: (err) => (this.error = err.message)
    });
  }

  resetForm(): void {
    this.editingId = null;
    this.form = { studentName: '', department: 'CSE', email: '', marks: 80 };
  }

  onSelect(s: Student): void {
    this.selectedStudent = s;
  }
}
