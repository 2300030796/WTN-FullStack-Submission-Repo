import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';

// Topics 14, 15, 16: Template-driven Forms, Reactive Forms, Form Validation
@Component({
  selector: 'app-forms-demo',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <div class="two-col">
      <mat-card>
        <mat-card-header><mat-card-title>Template-Driven Form</mat-card-title></mat-card-header>
        <mat-card-content style="margin-top:10px;">
          <form #tdForm="ngForm" (ngSubmit)="submitTemplate(tdForm.valid ?? false)">
            <mat-form-field appearance="outline" style="width:100%;">
              <mat-label>Student Name</mat-label>
              <input matInput name="name" [(ngModel)]="tdModel.name" required minlength="3">
            </mat-form-field>
            <mat-form-field appearance="outline" style="width:100%;">
              <mat-label>Email</mat-label>
              <input matInput name="email" type="email" [(ngModel)]="tdModel.email" required email>
            </mat-form-field>
            <button mat-flat-button color="primary" type="submit" [disabled]="tdForm.invalid">Submit Template Form</button>
          </form>
          @if (tdOutput) { <div class="info-banner" style="margin-top:10px;">{{ tdOutput }}</div> }
        </mat-card-content>
      </mat-card>

      <mat-card>
        <mat-card-header><mat-card-title>Reactive Form with Validation</mat-card-title></mat-card-header>
        <mat-card-content style="margin-top:10px;">
          <form [formGroup]="reactiveForm" (ngSubmit)="submitReactive()">
            <mat-form-field appearance="outline" style="width:100%;">
              <mat-label>Student Name</mat-label>
              <input matInput formControlName="studentName">
              @if (reactiveForm.get('studentName')?.invalid && reactiveForm.get('studentName')?.touched) {
                <mat-error>Name is required (min 3 chars)</mat-error>
              }
            </mat-form-field>
            <mat-form-field appearance="outline" style="width:100%;">
              <mat-label>Email</mat-label>
              <input matInput formControlName="email">
              @if (reactiveForm.get('email')?.invalid && reactiveForm.get('email')?.touched) {
                <mat-error>Enter a valid email address</mat-error>
              }
            </mat-form-field>
            <mat-form-field appearance="outline" style="width:100%;">
              <mat-label>Marks (0 - 100)</mat-label>
              <input matInput type="number" formControlName="marks">
              @if (reactiveForm.get('marks')?.invalid && reactiveForm.get('marks')?.touched) {
                <mat-error>Marks must be between 0 and 100</mat-error>
              }
            </mat-form-field>
            <button mat-flat-button color="accent" type="submit" [disabled]="reactiveForm.invalid">Submit Reactive Form</button>
          </form>
          @if (reactiveOutput) { <div class="info-banner" style="margin-top:10px;">{{ reactiveOutput }}</div> }
        </mat-card-content>
      </mat-card>
    </div>
  `
})
export class FormsDemoComponent {
  tdModel = { name: '', email: '' };
  tdOutput = '';
  reactiveForm: FormGroup;
  reactiveOutput = '';

  constructor(fb: FormBuilder) {
    this.reactiveForm = fb.group({
      studentName: ['', [Validators.required, Validators.minLength(3)]],
      email: ['', [Validators.required, Validators.email]],
      marks: [85, [Validators.required, Validators.min(0), Validators.max(100)]]
    });
  }

  submitTemplate(valid: boolean): void {
    if (valid) this.tdOutput = `Template Form Valid: ${this.tdModel.name} (${this.tdModel.email})`;
  }

  submitReactive(): void {
    if (this.reactiveForm.valid) {
      const v = this.reactiveForm.value;
      this.reactiveOutput = `Reactive Form Valid: ${v.studentName} | ${v.email} | Marks: ${v.marks}`;
    }
  }
}
