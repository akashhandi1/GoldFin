import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import Swal from 'sweetalert2';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule,
    MatButtonModule, MatIconModule,
  ],
  template: `
    <h1 class="page-title">My Profile</h1>
    <p class="page-sub">Manage your account details and security</p>

    @if (user(); as u) {
      <div class="layout">
        <div class="soft-card glass id-card fade-in">
          <div class="avatar">
            @if (u.avatarUrl) {
              <img [src]="u.avatarUrl" alt="avatar" />
            } @else {
              <span>{{ (u.fullName || u.username).charAt(0).toUpperCase() }}</span>
            }
          </div>
          <h3>{{ u.fullName || u.username }}</h3>
          <p class="muted">{{ '@' + u.username }}</p>
          <span class="role-chip bg-gold">{{ u.role }}</span>
          <div class="contact muted">
            <div><mat-icon>email</mat-icon> {{ u.email || '—' }}</div>
            <div><mat-icon>phone</mat-icon> {{ u.phone || '—' }}</div>
          </div>
        </div>

        <div class="forms">
          <div class="soft-card form-card fade-in">
            <h3>Update Profile</h3>
            <form [formGroup]="profileForm" (ngSubmit)="saveProfile()">
              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Full Name</mat-label>
                <input matInput formControlName="fullName" />
              </mat-form-field>
              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Email</mat-label>
                <input matInput type="email" formControlName="email" />
              </mat-form-field>
              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Phone</mat-label>
                <input matInput formControlName="phone" />
              </mat-form-field>
              <button mat-flat-button color="primary" type="submit" [disabled]="profileForm.invalid || savingProfile()">
                <mat-icon>save</mat-icon> Save Changes
              </button>
            </form>
          </div>

          <div class="soft-card form-card fade-in">
            <h3>Change Password</h3>
            <form [formGroup]="passwordForm" (ngSubmit)="savePassword()">
              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Current Password</mat-label>
                <input matInput type="password" formControlName="currentPassword" />
              </mat-form-field>
              <mat-form-field appearance="outline" class="full-width">
                <mat-label>New Password</mat-label>
                <input matInput type="password" formControlName="newPassword" />
              </mat-form-field>
              <button mat-flat-button color="primary" type="submit" [disabled]="passwordForm.invalid || savingPassword()">
                <mat-icon>lock_reset</mat-icon> Update Password
              </button>
            </form>
          </div>
        </div>
      </div>
    } @else {
      <div class="soft-card"><p class="muted">No user is currently signed in.</p></div>
    }
  `,
  styles: [`
    .layout { display: grid; grid-template-columns: 300px 1fr; gap: 18px; align-items: start; }
    @media (max-width: 860px) { .layout { grid-template-columns: 1fr; } }
    .id-card { padding: 24px; text-align: center; }
    .avatar { width: 88px; height: 88px; border-radius: 50%; margin: 0 auto 14px; display: flex; align-items: center; justify-content: center; font-size: 36px; font-weight: 700; color: #fff; background: var(--gold-light, #c9a227); overflow: hidden; }
    .avatar img { width: 100%; height: 100%; object-fit: cover; }
    .role-chip { display: inline-block; padding: 4px 14px; border-radius: 20px; font-size: 12px; font-weight: 600; margin-top: 6px; }
    .contact { margin-top: 18px; display: flex; flex-direction: column; gap: 8px; }
    .contact div { display: flex; align-items: center; justify-content: center; gap: 8px; }
    .contact mat-icon { font-size: 18px; height: 18px; width: 18px; }
    .forms { display: grid; gap: 18px; }
    .form-card { padding: 20px; }
    .form-card h3 { margin-top: 0; }
  `],
})
export class ProfileComponent {
  private auth = inject(AuthService);
  private fb = inject(FormBuilder);
  private snack = inject(MatSnackBar);

  user = this.auth.currentUser;
  savingProfile = signal(false);
  savingPassword = signal(false);

  profileForm = this.fb.group({
    fullName: [this.user()?.fullName ?? '', Validators.required],
    email: [this.user()?.email ?? '', Validators.email],
    phone: [this.user()?.phone ?? ''],
  });

  passwordForm = this.fb.group({
    currentPassword: ['', Validators.required],
    newPassword: ['', [Validators.required, Validators.minLength(6)]],
  });

  saveProfile(): void {
    if (this.profileForm.invalid) return;
    this.savingProfile.set(true);
    const v = this.profileForm.getRawValue();
    this.auth.updateProfile({
      fullName: v.fullName, email: v.email || undefined, phone: v.phone || undefined,
    }).subscribe({
      next: () => {
        this.savingProfile.set(false);
        this.snack.open('Profile updated', 'OK', { duration: 2500 });
      },
      error: () => { this.savingProfile.set(false); Swal.fire('Error', 'Could not update profile', 'error'); },
    });
  }

  savePassword(): void {
    if (this.passwordForm.invalid) return;
    this.savingPassword.set(true);
    const v = this.passwordForm.getRawValue();
    this.auth.changePassword(v.currentPassword!, v.newPassword!).subscribe({
      next: () => {
        this.savingPassword.set(false);
        this.passwordForm.reset();
        Swal.fire({ icon: 'success', title: 'Password changed', toast: true, position: 'top-end', timer: 2200, showConfirmButton: false });
      },
      error: () => { this.savingPassword.set(false); Swal.fire('Error', 'Could not change password. Check current password.', 'error'); },
    });
  }
}
