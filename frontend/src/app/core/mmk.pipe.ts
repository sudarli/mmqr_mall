import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'mmk', standalone: true })
export class MmkPipe implements PipeTransform {
  transform(value: number | null | undefined): string {
    if (value === null || value === undefined) {
      return '';
    }
    return `${value.toLocaleString('en-US')} MMK`;
  }
}
