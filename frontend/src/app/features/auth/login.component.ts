import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatFormFieldModule, MatInputModule,
    MatButtonModule, MatIconModule, MatProgressSpinnerModule,
  ],
  template: `
    <div class="login-bg">
      <div class="login-card glass fade-in">
        <div class="brand">
          <div class="logo bg-gold">G</div>
          <h1 class="title">GoldFin <span class="text-gold">ERP</span></h1>
          <p class="muted">Gold Shop & Gold Loan Management</p>
        </div>

        <form [formGroup]="form" (ngSubmit)="submit()">
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Username</mat-label>
            <input matInput formControlName="username" autocomplete="username">
            <mat-icon matSuffix>person</mat-icon>
          </mat-form-field>

          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Password</mat-label>
            <input matInput [type]="hide() ? 'password' : 'text'" formControlName="password" autocomplete="current-password">
            <button mat-icon-button matSuffix type="button" (click)="hide.set(!hide())">
              <mat-icon>{{ hide() ? 'visibility_off' : 'visibility' }}</mat-icon>
            </button>
          </mat-form-field>

          @if (error()) {
            <div class="error-box">{{ error() }}</div>
          }

          <button mat-flat-button color="primary" class="full-width submit" type="submit" [disabled]="loading()">
            @if (loading()) {
              <mat-spinner diameter="20"></mat-spinner>
            } @else {
              Sign In
            }
          </button>
        </form>

        <div class="hint muted">
          Default admin — <b>admin</b> / <b>Admin&#64;123</b>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .login-bg {
      min-height: 100vh; display: grid; place-items: center; padding: 20px;
      background:
        radial-gradient(at 20% 20%, rgba(212,175,55,.25), transparent 45%),
        radial-gradient(at 80% 80%, rgba(99,102,241,.22), transparent 45%),
        #0f1220;
    }
    .login-card { width: 100%; max-width: 410px; padding: 36px 30px; }
    .brand { text-align: center; margin-bottom: 18px; }
    .logo { width: 60px; height: 60px; border-radius: 16px; display: grid; place-items: center; font-weight: 800; font-size: 30px; margin: 0 auto 12px; }
    .title { margin: 0; font-weight: 800; font-size: 26px; color: #fff; }
    .submit { height: 46px; font-weight: 600; margin-top: 6px; }
    .error-box { background: rgba(239,68,68,.12); color: #ef4444; padding: 10px 12px; border-radius: 10px; font-size: 13px; margin-bottom: 12px; }
    .hint { text-align: center; margin-top: 16px; font-size: 13px; }
    :host ::ng-deep .login-card .mat-mdc-form-field { margin-bottom: 4px; }
    .muted { color: #aab; }
  `],
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);

  hide = signal(true);
  loading = signal(false);
  error = signal('');

  form = this.fb.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  submit(): void {
    if (this.form.invalid) return;
    this.loading.set(true);
    this.error.set('');
    const { username, password } = this.form.value;
    this.auth.login(username!, password!).subscribe({
      next: () => { this.loading.set(false); this.router.navigate(['/dashboard']); },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.error?.message || 'Login failed. Check your credentials.');
      },
    });
  }
}
