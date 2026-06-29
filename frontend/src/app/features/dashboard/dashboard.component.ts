import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { DashboardService } from '../../core/data.services';
import { DashboardSummary } from '../../core/models';
import { ChartComponent } from '../../shared/chart.component';

interface Kpi { label: string; value: number; icon: string; color: string; money?: boolean; }

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule, RouterLink, MatCardModule, MatIconModule, MatButtonModule,
    MatProgressBarModule, ChartComponent,
  ],
  template: `
    <h1 class="page-title">Dashboard</h1>
    <p class="page-sub">Business at a glance · {{ today | date:'fullDate' }}</p>

    @if (loading()) {
      <mat-progress-bar mode="indeterminate"></mat-progress-bar>
    }

    @if (loadError()) {
      <div class="soft-card center">
        <mat-icon class="text-gold">cloud_off</mat-icon>
        <p>Couldn't load the dashboard. Please check your connection.</p>
        <button mat-stroked-button (click)="reload()"><mat-icon>refresh</mat-icon> Retry</button>
      </div>
    }

    @if (data(); as d) {
      <!-- KPI cards -->
      <div class="kpi-grid">
        @for (k of kpis(); track k.label) {
          <div class="soft-card hover-lift kpi" [style.--accent]="k.color">
            <div class="kpi-icon" [style.background]="k.color">
              <mat-icon>{{ k.icon }}</mat-icon>
            </div>
            <div>
              <div class="kpi-value">{{ k.money ? (k.value | currency:'INR':'symbol':'1.0-0') : k.value }}</div>
              <div class="kpi-label muted">{{ k.label }}</div>
            </div>
          </div>
        }
      </div>

      <!-- Quick actions -->
      <div class="quick-actions">
        <button mat-flat-button color="primary" routerLink="/sales"><mat-icon>add</mat-icon> New Bill</button>
        <button mat-stroked-button routerLink="/loans"><mat-icon>account_balance</mat-icon> New Loan</button>
        <button mat-stroked-button routerLink="/customers"><mat-icon>person_add</mat-icon> Add Customer</button>
        <button mat-stroked-button routerLink="/inventory"><mat-icon>diamond</mat-icon> Add Item</button>
      </div>

      <!-- Charts -->
      <div class="chart-grid">
        <div class="soft-card chart-card">
          <h3>Daily Sales (30 days)</h3>
          <div class="chart-h"><app-chart type="line" label="Sales" [labels]="labels(d.dailySales)" [data]="values(d.dailySales)"></app-chart></div>
        </div>
        <div class="soft-card chart-card">
          <h3>Monthly Revenue</h3>
          <div class="chart-h"><app-chart type="bar" label="Revenue" [labels]="labels(d.monthlyRevenueSeries)" [data]="values(d.monthlyRevenueSeries)" [colors]="['#6366f1']"></app-chart></div>
        </div>
        <div class="soft-card chart-card">
          <h3>Collection Trend (7 days)</h3>
          <div class="chart-h"><app-chart type="line" label="Collections" [labels]="labels(d.collectionTrend)" [data]="values(d.collectionTrend)" [colors]="['#10b981']"></app-chart></div>
        </div>
        <div class="soft-card chart-card">
          <h3>Expense Breakdown</h3>
          <div class="chart-h">
            @if (d.expenseBreakdown.length) {
              <app-chart type="doughnut" [labels]="catLabels(d.expenseBreakdown)" [data]="catValues(d.expenseBreakdown)"></app-chart>
            } @else { <p class="muted center">No expenses recorded yet.</p> }
          </div>
        </div>
      </div>

      <!-- Lists -->
      <div class="list-grid">
        <div class="soft-card list-card">
          <h3><mat-icon>schedule</mat-icon> Upcoming Loan Dues</h3>
          @if (d.upcomingDueLoans.length) {
            @for (l of d.upcomingDueLoans; track l.loanNumber) {
              <div class="list-row">
                <span>{{ l.loanNumber }} · {{ l.customerName }}</span>
                <span class="text-gold">{{ l.outstanding | currency:'INR':'symbol':'1.0-0' }}</span>
              </div>
            }
          } @else { <p class="muted">No dues in the next 7 days.</p> }
        </div>

        <div class="soft-card list-card">
          <h3><mat-icon>warning</mat-icon> Low Stock Alerts</h3>
          @if (d.lowStockItems.length) {
            @for (i of d.lowStockItems; track i.sku) {
              <div class="list-row"><span>{{ i.name }} ({{ i.sku }})</span><span class="badge-low">{{ i.stock }} left</span></div>
            }
          } @else { <p class="muted">All items well stocked.</p> }
        </div>

        <div class="soft-card list-card">
          <h3><mat-icon>receipt</mat-icon> Recent Bills</h3>
          @if (d.recentBills.length) {
            @for (b of d.recentBills; track b.invoiceNumber) {
              <div class="list-row"><span>{{ b.invoiceNumber }} · {{ b.customerName }}</span><span>{{ b.amount | currency:'INR':'symbol':'1.0-0' }}</span></div>
            }
          } @else { <p class="muted">No bills yet.</p> }
        </div>

        <div class="soft-card list-card">
          <h3><mat-icon>people</mat-icon> Recent Customers</h3>
          @if (d.recentCustomers.length) {
            @for (c of d.recentCustomers; track c.mobile) {
              <div class="list-row"><span>{{ c.name }}</span><span class="muted">{{ c.mobile }}</span></div>
            }
          } @else { <p class="muted">No customers yet.</p> }
        </div>
      </div>
    }
  `,
  styles: [`
    .kpi-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 14px; margin-bottom: 18px; }
    .kpi { display: flex; align-items: center; gap: 14px; padding: 18px; }
    .kpi-icon { width: 50px; height: 50px; border-radius: 14px; display: grid; place-items: center; color: #fff; }
    .kpi-value { font-size: 22px; font-weight: 800; }
    .kpi-label { font-size: 13px; }
    .quick-actions { display: flex; gap: 10px; flex-wrap: wrap; margin-bottom: 18px; }
    .chart-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); gap: 14px; margin-bottom: 18px; }
    .chart-card { padding: 16px; }
    .chart-card h3 { margin: 0 0 10px; font-size: 15px; }
    .chart-h { height: 240px; }
    .center { text-align: center; padding-top: 80px; }
    .list-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 14px; }
    .list-card { padding: 16px; }
    .list-card h3 { margin: 0 0 12px; font-size: 15px; display: flex; align-items: center; gap: 8px; }
    .list-row { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid rgba(150,150,150,.12); font-size: 14px; }
    .list-row:last-child { border-bottom: none; }
    .badge-low { background: rgba(239,68,68,.15); color: #ef4444; padding: 2px 8px; border-radius: 8px; font-size: 12px; }
  `],
})
export class DashboardComponent implements OnInit {
  private service = inject(DashboardService);
  today = new Date();
  loading = signal(true);
  loadError = signal(false);
  data = signal<DashboardSummary | null>(null);

  kpis = signal<Kpi[]>([]);

  reload(): void { this.loadError.set(false); this.loading.set(true); this.ngOnInit(); }

  ngOnInit(): void {
    this.service.summary().subscribe({
      next: (d) => {
        this.data.set(d);
        this.kpis.set([
          { label: "Today's Sales", value: d.todaySales, icon: 'point_of_sale', color: '#d4af37', money: true },
          { label: "Today's Loans", value: d.todayLoanDisbursed, icon: 'account_balance', color: '#6366f1', money: true },
          { label: "Today's Collections", value: d.todayCollections, icon: 'savings', color: '#10b981', money: true },
          { label: "Today's Profit", value: d.todayProfit, icon: 'trending_up', color: '#f59e0b', money: true },
          { label: 'Monthly Revenue', value: d.monthlyRevenue, icon: 'calendar_month', color: '#3b82f6', money: true },
          { label: 'Outstanding Loans', value: d.outstandingLoans, icon: 'request_quote', color: '#ef4444', money: true },
          { label: 'Gold Stock Value', value: d.goldStockValue, icon: 'diamond', color: '#8b5cf6', money: true },
          { label: 'Gold Weight (g)', value: d.goldStockWeight, icon: 'scale', color: '#0ea5e9' },
        ]);
        this.loading.set(false);
      },
      error: () => { this.loading.set(false); this.loadError.set(true); },
    });
  }

  labels = (arr: { label: string; value: number }[]) => (arr || []).map((x) => x.label);
  values = (arr: { label: string; value: number }[]) => (arr || []).map((x) => x.value);
  catLabels = (arr: { category: string; amount: number }[]) => (arr || []).map((x) => x.category);
  catValues = (arr: { category: string; amount: number }[]) => (arr || []).map((x) => x.amount);
}
