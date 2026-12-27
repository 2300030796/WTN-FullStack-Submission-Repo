import { Pipe, PipeTransform } from '@angular/core';

// Topic 7: Custom Pipe
@Pipe({ name: 'grade', standalone: true })
export class GradePipe implements PipeTransform {
  transform(marks: number): string {
    if (marks >= 90) return 'A+';
    if (marks >= 80) return 'A';
    if (marks >= 70) return 'B+';
    if (marks >= 60) return 'B';
    return marks >= 40 ? 'C' : 'F';
  }
}
