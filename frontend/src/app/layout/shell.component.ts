import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuthService } from '../core/auth.service';
import { ThemeService } from '../core/theme.service';

interface NavItem { label: string; icon: string; route: string; roles?: string[]; }

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [
    CommonModule, RouterOutlet, RouterLink, RouterLinkActive,
    MatSidenavModule, MatToolbarModule, MatListModule, MatIconModule,
    MatButtonModule, MatMenuModule, MatTooltipModule,
  ],
  template: `
    <mat-sidenav-container class="shell">
      <mat-sidenav #sn [mode]="collapsed() ? 'over' : 'side'" [opened]="!collapsed()" class="sidebar glass">
        <div class="brand">
          <div class="logo bg-gold">G</div>
          <div class="brand-text">
            <div class="brand-name">GoldFin</div>
            <div class="brand-sub">ERP Suite</div>
          </div>
        </div>
        <mat-nav-list>
          @for (item of nav; track item.route) {
            <a mat-list-item [routerLink]="item.route" routerLinkActive="active-link">
              <mat-icon matListItemIcon>{{ item.icon }}</mat-icon>
              <span matListItemTitle>{{ item.label }}</span>
            </a>
          }
        </mat-nav-list>
        <div class="sidebar-footer muted">v1.0 · © 2026 GoldFin</div>
      </mat-sidenav>

      <mat-sidenav-content class="content">
        <mat-toolbar class="topbar glass">
          <button mat-icon-button (click)="collapsed.set(!collapsed())">
            <mat-icon>menu</mat-icon>
          </button>
          <span class="topbar-title">Welcome, {{ user()?.fullName || user()?.username }}</span>
          <span class="spacer"></span>

          <button mat-icon-button (click)="theme.toggle()" [matTooltip]="theme.dark() ? 'Light mode' : 'Dark mode'">
            <mat-icon>{{ theme.dark() ? 'light_mode' : 'dark_mode' }}</mat-icon>
          </button>
          <button mat-icon-button matTooltip="Notifications">
            <mat-icon>notifications</mat-icon>
          </button>

          <button mat-button [matMenuTriggerFor]="profileMenu" class="profile-btn">
            <div class="avatar bg-gold">{{ (user()?.username || 'U')[0].toUpperCase() }}</div>
            <span class="d-none d-md-inline">{{ user()?.role }}</span>
            <mat-icon>arrow_drop_down</mat-icon>
          </button>
          <mat-menu #profileMenu="matMenu">
            <button mat-menu-item routerLink="/profile"><mat-icon>person</mat-icon> Profile</button>
            <button mat-menu-item (click)="auth.logout()"><mat-icon>logout</mat-icon> Logout</button>
          </mat-menu>
        </mat-toolbar>

        <div class="page-wrap fade-in">
          <router-outlet />
        </div>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: [`
    .shell { height: 100vh; }
    .sidebar { width: 250px; border: none; padding: 8px; }
    .brand { display: flex; align-items: center; gap: 12px; padding: 18px 14px 10px; }
    .logo { width: 42px; height: 42px; border-radius: 12px; display: grid; place-items: center; font-weight: 800; font-size: 20px; }
    .brand-name { font-weight: 800; font-size: 18px; }
    .brand-sub { font-size: 12px; color: var(--text-muted); }
    .active-link { background: linear-gradient(135deg, rgba(212,175,55,.18), rgba(212,175,55,.05)); border-radius: 12px; color: var(--gold-light); font-weight: 600; }
    .sidebar-footer { text-align: center; font-size: 11px; padding: 16px 0; }
    .content { background: transparent; }
    .topbar { position: sticky; top: 8px; margin: 8px; border-radius: 16px; display: flex; gap: 6px; z-index: 50; background: var(--surface-solid); }
    .topbar-title { font-weight: 600; margin-left: 6px; }
    .avatar { width: 30px; height: 30px; border-radius: 50%; display: grid; place-items: center; font-weight: 700; font-size: 14px; margin-right: 6px; }
    .profile-btn { display: flex; align-items: center; }
    .page-wrap { padding: 14px 18px 40px; }
  `],
})
export class ShellComponent {
  auth = inject(AuthService);
  theme = inject(ThemeService);
  collapsed = signal(window.innerWidth < 992);
  user = this.auth.currentUser;

  nav: NavItem[] = [
    { label: 'Dashboard', icon: 'dashboard', route: '/dashboard' },
    { label: 'Customers', icon: 'people', route: '/customers' },
    { label: 'Inventory', icon: 'diamond', route: '/inventory' },
    { label: 'Sales / Billing', icon: 'receipt_long', route: '/sales' },
    { label: 'Gold Loans', icon: 'account_balance', route: '/loans' },
    { label: 'Expenses', icon: 'payments', route: '/expenses' },
  ];
}
