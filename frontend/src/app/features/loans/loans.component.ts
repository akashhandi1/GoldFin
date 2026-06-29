import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatSnackBar } from '@angular/material/snack-bar';
import Swal from 'sweetalert2';
import { LoanService, CustomerService } from '../../core/data.services';
import { GoldLoan, Customer, Purity, InstallmentFrequency, PaymentMode } from '../../core/models';

@Component({
  selector: 'app-loans',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatCardModule, MatTableModule, MatPaginatorModule,
    MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule,
    MatTooltipModule, MatChipsModule, MatProgressBarModule, MatExpansionModule,
  ],
  template: `
    <h1 class="page-title">Gold Loans</h1>
    <p class="page-sub">Loan accounts, schedules and collections</p>

    @if (alerts(); as a) {
      <div class="soft-card glass alert-banner fade-in">
        <mat-icon class="text-gold">notifications_active</mat-icon>
        <span><strong>{{ (a.dueToday?.length) ?? 0 }}</strong> due today</span>
        <span class="sep">·</span>
        <span><strong class="overdue">{{ (a.overdue?.length) ?? 0 }}</strong> overdue</span>
      </div>
    }

    <mat-expansion-panel class="soft-card new-panel fade-in">
      <mat-expansion-panel-header>
        <mat-panel-title><mat-icon class="text-gold">add_circle</mat-icon> &nbsp; New Loan</mat-panel-title>
      </mat-expansion-panel-header>

      <form [formGroup]="form" (ngSubmit)="submit()">
        <div class="head-grid">
          <mat-form-field appearance="outline">
            <mat-label>Customer</mat-label>
            <mat-select formControlName="customerId">
              @for (c of customers(); track c.id) {
                <mat-option [value]="c.id">{{ c.name }} ({{ c.mobile }})</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Loan Amount</mat-label>
            <input matInput type="number" formControlName="loanAmount" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Interest Rate %</mat-label>
            <input matInput type="number" formControlName="interestRatePercent" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Current Gold Rate</mat-label>
            <input matInput type="number" formControlName="currentGoldRate" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Weight (g)</mat-label>
            <input matInput type="number" formControlName="weight" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Purity</mat-label>
            <mat-select formControlName="purity">
              @for (p of purities; track p) { <mat-option [value]="p">{{ p }}</mat-option> }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Duration (days)</mat-label>
            <input matInput type="number" formControlName="durationDays" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Frequency</mat-label>
            <mat-select formControlName="frequency">
              @for (f of frequencies; track f) { <mat-option [value]="f">{{ f }}</mat-option> }
            </mat-select>
          </mat-form-field>
          @if (form.controls.frequency.value === 'CUSTOM') {
            <mat-form-field appearance="outline">
              <mat-label>Custom Interval (days)</mat-label>
              <input matInput type="number" formControlName="customIntervalDays" />
            </mat-form-field>
          }
        </div>
        <mat-form-field appearance="outline" class="full-width">
          <mat-label>Ornament Description</mat-label>
          <textarea matInput formControlName="ornamentDescription" rows="2"></textarea>
        </mat-form-field>
        <div class="actions">
          <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid || saving()">
            <mat-icon>account_balance</mat-icon> Create Loan
          </button>
          <button mat-stroked-button type="button" (click)="resetForm()">Reset</button>
        </div>
      </form>
    </mat-expansion-panel>

    <div class="soft-card list-card fade-in">
      <div class="toolbar">
        <mat-form-field appearance="outline" class="search">
          <mat-label>Search loans</mat-label>
          <input matInput [value]="query()" (input)="onSearch($any($event.target).value)"
                 placeholder="Loan no, customer" />
          <mat-icon matSuffix>search</mat-icon>
        </mat-form-field>
      </div>

      @if (loading()) { <mat-progress-bar mode="indeterminate"></mat-progress-bar> }

      <table mat-table [dataSource]="rows()" class="full-width">
        <ng-container matColumnDef="loanNumber">
          <th mat-header-cell *matHeaderCellDef>Loan No</th>
          <td mat-cell *matCellDef="let l">{{ l.loanNumber || ('#' + l.id) }}</td>
        </ng-container>
        <ng-container matColumnDef="customerName">
          <th mat-header-cell *matHeaderCellDef>Customer</th>
          <td mat-cell *matCellDef="let l">{{ l.customerName || '—' }}</td>
        </ng-container>
        <ng-container matColumnDef="loanAmount">
          <th mat-header-cell *matHeaderCellDef class="text-end">Amount</th>
          <td mat-cell *matCellDef="let l" class="text-end">{{ (l.loanAmount ?? 0) | currency:'INR':'symbol':'1.0-2' }}</td>
        </ng-container>
        <ng-container matColumnDef="outstandingPrincipal">
          <th mat-header-cell *matHeaderCellDef class="text-end">Outstanding</th>
          <td mat-cell *matCellDef="let l" class="text-end">{{ (l.outstandingPrincipal ?? 0) | currency:'INR':'symbol':'1.0-2' }}</td>
        </ng-container>
        <ng-container matColumnDef="dueDate">
          <th mat-header-cell *matHeaderCellDef>Due</th>
          <td mat-cell *matCellDef="let l">{{ l.dueDate ? (l.dueDate | date:'mediumDate') : '—' }}</td>
        </ng-container>
        <ng-container matColumnDef="status">
          <th mat-header-cell *matHeaderCellDef>Status</th>
          <td mat-cell *matCellDef="let l"><mat-chip>{{ l.status || '—' }}</mat-chip></td>
        </ng-container>
        <ng-container matColumnDef="actions">
          <th mat-header-cell *matHeaderCellDef class="text-end">Actions</th>
          <td mat-cell *matCellDef="let l" class="text-end">
            <button mat-icon-button color="primary" matTooltip="View" (click)="view(l)"><mat-icon>visibility</mat-icon></button>
            <button mat-icon-button matTooltip="Receive Payment" (click)="openPay(l)"><mat-icon>payments</mat-icon></button>
            <button mat-icon-button color="warn" matTooltip="Release" (click)="confirmRelease(l)"><mat-icon>lock_open</mat-icon></button>
          </td>
        </ng-container>
        <tr mat-header-row *matHeaderRowDef="cols"></tr>
        <tr mat-row *matRowDef="let row; columns: cols"></tr>
      </table>

      @if (!loading() && rows().length === 0) {
        <p class="muted empty">No loans found.</p>
      }

      <mat-paginator [length]="total()" [pageSize]="size()" [pageIndex]="page()"
                     [pageSizeOptions]="[5,10,25,50]" (page)="onPage($event)"></mat-paginator>
    </div>

    @if (detail(); as d) {
      <div class="soft-card glass detail-card fade-in">
        <div class="detail-head">
          <h3>{{ d.loanNumber || ('Loan #' + d.id) }} — {{ d.customerName }}</h3>
          <button mat-icon-button (click)="detail.set(null)"><mat-icon>close</mat-icon></button>
        </div>
        <div class="detail-meta muted">
          Outstanding: {{ (d.outstandingPrincipal ?? 0) | currency:'INR':'symbol':'1.0-2' }} ·
          Interest Accrued: {{ (d.totalInterestAccrued ?? 0) | currency:'INR':'symbol':'1.0-2' }} ·
          Total Paid: {{ (d.totalPaid ?? 0) | currency:'INR':'symbol':'1.0-2' }}
        </div>

        <h4>Installment Schedule</h4>
        @if (d.installments && d.installments.length) {
          <table mat-table [dataSource]="d.installments" class="full-width sub-table">
            <ng-container matColumnDef="installmentNumber">
              <th mat-header-cell *matHeaderCellDef>#</th>
              <td mat-cell *matCellDef="let s">{{ s.installmentNumber }}</td>
            </ng-container>
            <ng-container matColumnDef="dueDate">
              <th mat-header-cell *matHeaderCellDef>Due Date</th>
              <td mat-cell *matCellDef="let s">{{ s.dueDate ? (s.dueDate | date:'mediumDate') : '—' }}</td>
            </ng-container>
            <ng-container matColumnDef="principalDue">
              <th mat-header-cell *matHeaderCellDef class="text-end">Principal</th>
              <td mat-cell *matCellDef="let s" class="text-end">{{ (s.principalDue ?? 0) | currency:'INR':'symbol':'1.0-2' }}</td>
            </ng-container>
            <ng-container matColumnDef="interestDue">
              <th mat-header-cell *matHeaderCellDef class="text-end">Interest</th>
              <td mat-cell *matCellDef="let s" class="text-end">{{ (s.interestDue ?? 0) | currency:'INR':'symbol':'1.0-2' }}</td>
            </ng-container>
            <ng-container matColumnDef="totalDue">
              <th mat-header-cell *matHeaderCellDef class="text-end">Total</th>
              <td mat-cell *matCellDef="let s" class="text-end">{{ (s.totalDue ?? 0) | currency:'INR':'symbol':'1.0-2' }}</td>
            </ng-container>
            <ng-container matColumnDef="status">
              <th mat-header-cell *matHeaderCellDef>Status</th>
              <td mat-cell *matCellDef="let s"><mat-chip>{{ s.status || '—' }}</mat-chip></td>
            </ng-container>
            <tr mat-header-row *matHeaderRowDef="scheduleCols"></tr>
            <tr mat-row *matRowDef="let row; columns: scheduleCols"></tr>
          </table>
        } @else {
          <p class="muted">No installment schedule.</p>
        }

        <h4>Payments</h4>
        @if (d.payments && d.payments.length) {
          <table mat-table [dataSource]="d.payments" class="full-width sub-table">
            <ng-container matColumnDef="date">
              <th mat-header-cell *matHeaderCellDef>Date</th>
              <td mat-cell *matCellDef="let p">{{ (p.paymentDate || p.date) ? ((p.paymentDate || p.date) | date:'mediumDate') : '—' }}</td>
            </ng-container>
            <ng-container matColumnDef="amount">
              <th mat-header-cell *matHeaderCellDef class="text-end">Amount</th>
              <td mat-cell *matCellDef="let p" class="text-end">{{ (p.amount ?? 0) | currency:'INR':'symbol':'1.0-2' }}</td>
            </ng-container>
            <ng-container matColumnDef="type">
              <th mat-header-cell *matHeaderCellDef>Type</th>
              <td mat-cell *matCellDef="let p">{{ p.paymentType || p.type || '—' }}</td>
            </ng-container>
            <ng-container matColumnDef="receipt">
              <th mat-header-cell *matHeaderCellDef class="text-end">Receipt</th>
              <td mat-cell *matCellDef="let p" class="text-end">
                <button mat-icon-button color="primary" matTooltip="Download" (click)="receipt(d, p)" [disabled]="p.id == null">
                  <mat-icon>download</mat-icon>
                </button>
              </td>
            </ng-container>
            <tr mat-header-row *matHeaderRowDef="paymentCols"></tr>
            <tr mat-row *matRowDef="let row; columns: paymentCols"></tr>
          </table>
        } @else {
          <p class="muted">No payments recorded.</p>
        }
      </div>
    }

    @if (payLoan(); as pl) {
      <div class="soft-card glass pay-card fade-in">
        <div class="detail-head">
          <h3>Receive Payment — {{ pl.loanNumber || ('#' + pl.id) }}</h3>
          <button mat-icon-button (click)="payLoan.set(null)"><mat-icon>close</mat-icon></button>
        </div>
        <form [formGroup]="payForm" (ngSubmit)="submitPay()">
          <div class="head-grid">
            <mat-form-field appearance="outline">
              <mat-label>Amount</mat-label>
              <input matInput type="number" formControlName="amount" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Payment Type</mat-label>
              <mat-select formControlName="paymentType">
                @for (t of paymentTypes; track t) { <mat-option [value]="t">{{ t }}</mat-option> }
              </mat-select>
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Payment Mode</mat-label>
              <mat-select formControlName="paymentMode">
                @for (m of modes; track m) { <mat-option [value]="m">{{ m }}</mat-option> }
              </mat-select>
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Penalty</mat-label>
              <input matInput type="number" formControlName="penalty" />
            </mat-form-field>
          </div>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Notes</mat-label>
            <textarea matInput formControlName="notes" rows="2"></textarea>
          </mat-form-field>
          <div class="actions">
            <button mat-flat-button color="primary" type="submit" [disabled]="payForm.invalid || saving()">
              <mat-icon>check</mat-icon> Record Payment
            </button>
            <button mat-stroked-button type="button" (click)="payLoan.set(null)">Cancel</button>
          </div>
        </form>
      </div>
    }
  `,
  styles: [`
    .alert-banner { display: flex; align-items: center; gap: 10px; padding: 12px 16px; margin-bottom: 16px; }
    .alert-banner .sep { color: var(--text-muted); }
    .alert-banner .overdue { color: #c62828; }
    .new-panel { margin-bottom: 18px; }
    .head-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 12px; }
    .actions { display: flex; gap: 10px; margin-top: 8px; }
    .toolbar { display: flex; gap: 12px; align-items: center; margin-bottom: 8px; }
    .search { flex: 1; max-width: 420px; }
    .list-card, .detail-card, .pay-card { padding: 16px; }
    .detail-card, .pay-card { margin-top: 18px; }
    .detail-head { display: flex; justify-content: space-between; align-items: center; }
    .detail-meta { margin-bottom: 12px; }
    .sub-table { margin-bottom: 12px; }
    .empty { text-align: center; padding: 24px; }
    .text-end { text-align: right; }
    h4 { margin: 14px 0 8px; }
    table { width: 100%; }
  `],
})
export class LoansComponent implements OnInit {
  private svc = inject(LoanService);
  private custSvc = inject(CustomerService);
  private fb = inject(FormBuilder);
  private snack = inject(MatSnackBar);

  cols = ['loanNumber', 'customerName', 'loanAmount', 'outstandingPrincipal', 'dueDate', 'status', 'actions'];
  scheduleCols = ['installmentNumber', 'dueDate', 'principalDue', 'interestDue', 'totalDue', 'status'];
  paymentCols = ['date', 'amount', 'type', 'receipt'];
  purities: Purity[] = ['K24', 'K22', 'K18', 'K14', 'SILVER', 'OTHER'];
  frequencies: InstallmentFrequency[] = ['WEEKLY', 'FORTNIGHTLY', 'MONTHLY', 'QUARTERLY', 'CUSTOM'];
  modes: PaymentMode[] = ['CASH', 'UPI', 'CARD', 'BANK', 'MIXED'];
  paymentTypes = ['PARTIAL', 'INTEREST_ONLY', 'PRINCIPAL_ONLY', 'FULL_SETTLEMENT', 'ADVANCE', 'INSTALLMENT'];

  rows = signal<GoldLoan[]>([]);
  customers = signal<Customer[]>([]);
  total = signal(0);
  page = signal(0);
  size = signal(10);
  query = signal('');
  loading = signal(false);
  saving = signal(false);
  alerts = signal<any | null>(null);
  detail = signal<GoldLoan | null>(null);
  payLoan = signal<GoldLoan | null>(null);

  private searchTimer: any;

  form = this.fb.group({
    customerId: [null as number | null, Validators.required],
    loanAmount: [null as number | null, [Validators.required, Validators.min(1)]],
    interestRatePercent: [null as number | null, Validators.required],
    currentGoldRate: [null as number | null],
    weight: [null as number | null],
    purity: ['K22' as Purity],
    ornamentDescription: [''],
    durationDays: [null as number | null],
    frequency: ['MONTHLY' as InstallmentFrequency],
    customIntervalDays: [null as number | null],
  });

  payForm = this.fb.group({
    amount: [null as number | null, [Validators.required, Validators.min(0.01)]],
    paymentType: ['PARTIAL', Validators.required],
    paymentMode: ['CASH' as PaymentMode],
    penalty: [0],
    notes: [''],
  });

  ngOnInit(): void {
    this.custSvc.search('', 0, 100).subscribe((res) => this.customers.set(res.content));
    this.svc.alerts().subscribe((a) => this.alerts.set(a));
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.svc.search(this.query(), this.page(), this.size()).subscribe({
      next: (res) => {
        if (!res.content.length && this.page() > 0) { this.page.set(this.page() - 1); this.load(); return; }
        this.rows.set(res.content); this.total.set(res.totalElements); this.loading.set(false);
      },
      error: () => { this.loading.set(false); this.snack.open('Could not load loans. Check your connection.', 'Retry', { duration: 4000 }).onAction().subscribe(() => this.load()); },
    });
  }

  onSearch(v: string): void {
    this.query.set(v);
    clearTimeout(this.searchTimer);
    this.searchTimer = setTimeout(() => { this.page.set(0); this.load(); }, 300);
  }

  onPage(e: PageEvent): void { this.page.set(e.pageIndex); this.size.set(e.pageSize); this.load(); }

  resetForm(): void {
    this.form.reset({ purity: 'K22', frequency: 'MONTHLY' });
  }

  submit(): void {
    if (this.form.invalid) return;
    this.saving.set(true);
    const v = this.form.getRawValue();
    const payload: GoldLoan = {
      customerId: v.customerId!,
      loanAmount: v.loanAmount!,
      interestRatePercent: v.interestRatePercent!,
      currentGoldRate: v.currentGoldRate ?? undefined,
      weight: v.weight ?? undefined,
      purity: v.purity ?? undefined,
      ornamentDescription: v.ornamentDescription || undefined,
      durationDays: v.durationDays ?? undefined,
      frequency: v.frequency ?? undefined,
      customIntervalDays: v.customIntervalDays ?? undefined,
    };
    this.svc.create(payload).subscribe({
      next: () => {
        this.saving.set(false);
        Swal.fire({ icon: 'success', title: 'Loan created', toast: true, position: 'top-end', timer: 2000, showConfirmButton: false });
        this.resetForm();
        this.load();
      },
      error: () => { this.saving.set(false); Swal.fire('Error', 'Could not create loan', 'error'); },
    });
  }

  view(l: GoldLoan): void {
    if (l.id == null) return;
    this.svc.get(l.id).subscribe({
      next: (d) => this.detail.set(d),
      error: () => Swal.fire('Error', 'Could not load loan', 'error'),
    });
  }

  openPay(l: GoldLoan): void {
    this.payForm.reset({ paymentType: 'PARTIAL', paymentMode: 'CASH', penalty: 0 });
    this.payLoan.set(l);
  }

  submitPay(): void {
    const l = this.payLoan();
    if (this.payForm.invalid || !l || l.id == null) return;
    this.saving.set(true);
    const v = this.payForm.getRawValue();
    const payload = {
      amount: v.amount,
      paymentType: v.paymentType,
      paymentMode: v.paymentMode,
      penalty: Number(v.penalty) || 0,
      notes: v.notes || undefined,
    };
    this.svc.pay(l.id, payload).subscribe({
      next: () => {
        this.saving.set(false);
        this.snack.open('Payment recorded', 'OK', { duration: 2500 });
        this.payLoan.set(null);
        this.load();
        if (this.detail()?.id === l.id) this.view(l);
      },
      error: () => { this.saving.set(false); Swal.fire('Error', 'Could not record payment', 'error'); },
    });
  }

  confirmRelease(l: GoldLoan): void {
    Swal.fire({
      title: 'Release loan?', text: `${l.loanNumber || ('#' + l.id)} will be marked released.`, icon: 'warning',
      showCancelButton: true, confirmButtonText: 'Release', confirmButtonColor: '#d33',
    }).then((r) => {
      if (r.isConfirmed && l.id != null) {
        this.svc.release(l.id).subscribe({
          next: () => { Swal.fire({ icon: 'success', title: 'Released', toast: true, position: 'top-end', timer: 2000, showConfirmButton: false }); this.load(); },
          error: () => Swal.fire('Error', 'Could not release loan', 'error'),
        });
      }
    });
  }

  receipt(l: GoldLoan, p: any): void {
    if (l.id == null || p.id == null) return;
    this.svc.downloadReceipt(l.id, p.id).subscribe({
      next: (blob) => this.saveBlob(blob, `receipt-${l.loanNumber || l.id}-${p.id}.pdf`),
      error: () => Swal.fire('Error', 'Could not download receipt', 'error'),
    });
  }

  private saveBlob(blob: Blob, filename: string): void {
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url; a.download = filename; a.click();
    URL.revokeObjectURL(url);
  }
}
