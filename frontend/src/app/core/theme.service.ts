import { Injectable, signal } from '@angular/core';

const KEY = 'goldfin.theme';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  readonly dark = signal<boolean>(localStorage.getItem(KEY) === 'dark');

  constructor() {
    this.apply();
  }

  toggle(): void {
    this.dark.update((v) => !v);
    localStorage.setItem(KEY, this.dark() ? 'dark' : 'light');
    this.apply();
  }

  private apply(): void {
    document.body.classList.toggle('dark-theme', this.dark());
  }
}
