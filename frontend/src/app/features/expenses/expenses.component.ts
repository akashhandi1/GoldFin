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
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import Swal from 'sweetalert2';
import { ExpenseService } from '../../core/data.services';
import { PaymentMode } from '../../core/models';

@Component({
  selector: 'app-expenses',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatCardModule, MatTableModule, MatPaginatorModule,
    MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule,
    MatTooltipModule, MatProgressBarModule, MatDatepickerModule, MatNativeDateModule,
  ],
  template: `
    <h1 class="page-title">Expenses</h1>
    <p class="page-sub">Track operating costs and outflows</p>

    <div class="layout">
      <div class="soft-card list-card fade-in">
        @if (loading()) { <mat-progress-bar mode="indeterminate"></mat-progress-bar> }

        <table mat-table [dataSource]="rows()" class="full-width">
          <ng-container matColumnDef="category">
            <th mat-header-cell *matHeaderCellDef>Category</th>
            <td mat-cell *matCellDef="let e">{{ e.category || '—' }}</td>
          </ng-container>
          <ng-container matColumnDef="title">
            <th mat-header-cell *matHeaderCellDef>Title</th>
            <td mat-cell *matCellDef="let e">{{ e.title || '—' }}</td>
          </ng-container>
          <ng-container matColumnDef="amount">
            <th mat-header-cell *matHeaderCellDef class="text-end">Amount</th>
            <td mat-cell *matCellDef="let e" class="text-end">{{ (e.amount ?? 0) | currency:'INR':'symbol':'1.0-2' }}</td>
          </ng-container>
          <ng-container matColumnDef="expenseDate">
            <th mat-header-cell *matHeaderCellDef>Date</th>
            <td mat-cell *matCellDef="let e">{{ e.expenseDate ? (e.expenseDate | date:'mediumDate') : '—' }}</td>
          </ng-container>
          <ng-container matColumnDef="paymentMode">
            <th mat-header-cell *matHeaderCellDef>Mode</th>
            <td mat-cell *matCellDef="let e">{{ e.paymentMode || '—' }}</td>
          </ng-container>
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef class="text-end">Actions</th>
            <td mat-cell *matCellDef="let e" class="text-end">
              <button mat-icon-button color="primary" matTooltip="Edit" (click)="edit(e)"><mat-icon>edit</mat-icon></button>
              <button mat-icon-button color="warn" matTooltip="Delete" (click)="confirmDelete(e)"><mat-icon>delete</mat-icon></button>
            </td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="cols"></tr>
          <tr mat-row *matRowDef="let row; columns: cols"></tr>
        </table>

        @if (!loading() && rows().length === 0) {
          <p class="muted empty">No expenses recorded.</p>
        }

        <mat-paginator [length]="total()" [pageSize]="size()" [pageIndex]="page()"
                       [pageSizeOptions]="[5,10,25,50]" (page)="onPage($event)"></mat-paginator>
      </div>

      <div class="soft-card form-card glass fade-in">
        <h3>{{ editing() ? 'Edit Expense' : 'Add Expense' }}</h3>
        <form [formGroup]="form" (ngSubmit)="save()">
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Category</mat-label>
            <input matInput formControlName="category" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Title</mat-label>
            <input matInput formControlName="title" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Amount</mat-label>
            <input matInput type="number" formControlName="amount" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Expense Date</mat-label>
            <input matInput [matDatepicker]="picker" formControlName="expenseDate" />
            <mat-datepicker-toggle matSuffix [for]="picker"></mat-datepicker-toggle>
            <mat-datepicker #picker></mat-datepicker>
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Payment Mode</mat-label>
            <mat-select formControlName="paymentMode">
              @for (m of modes; track m) { <mat-option [value]="m">{{ m }}</mat-option> }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Vendor</mat-label>
            <input matInput formControlName="vendor" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Notes</mat-label>
            <textarea matInput formControlName="notes" rows="2"></textarea>
          </mat-form-field>
          <div class="actions">
            <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid || saving()">
              <mat-icon>save</mat-icon> {{ editing() ? 'Update' : 'Create' }}
            </button>
            <button mat-stroked-button type="button" (click)="newExpense()">Clear</button>
          </div>
        </form>
      </div>
    </div>
  `,
  styles: [`
    .layout { display: grid; grid-template-columns: 1fr 360px; gap: 18px; align-items: start; }
    @media (max-width: 960px) { .layout { grid-template-columns: 1fr; } }
    .list-card, .form-card { padding: 16px; }
    .actions { display: flex; gap: 10px; margin-top: 8px; }
    .empty { text-align: center; padding: 24px; }
    .text-end { text-align: right; }
    table { width: 100%; }
  `],
})
export class ExpensesComponent implements OnInit {
  private svc = inject(ExpenseService);
  private fb = inject(FormBuilder);
  private snack = inject(MatSnackBar);

  cols = ['category', 'title', 'amount', 'expenseDate', 'paymentMode', 'actions'];
  modes: PaymentMode[] = ['CASH', 'UPI', 'CARD', 'BANK', 'MIXED'];

  rows = signal<any[]>([]);
  total = signal(0);
  page = signal(0);
  size = signal(10);
  loading = signal(false);
  saving = signal(false);
  editing = signal<any | null>(null);

  form = this.fb.group({
    category: ['', Validators.required],
    title: ['', Validators.required],
    amount: [null as number | null, [Validators.required, Validators.min(0.01)]],
    expenseDate: [new Date() as Date | null],
    paymentMode: ['CASH' as PaymentMode],
    vendor: [''],
    notes: [''],
  });

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading.set(true);
    this.svc.list(this.page(), this.size()).subscribe({
      next: (res) => {
        if (!res.content.length && this.page() > 0) { this.page.set(this.page() - 1); this.load(); return; }
        this.rows.set(res.content); this.total.set(res.totalElements); this.loading.set(false);
      },
      error: () => { this.loading.set(false); this.snack.open('Could not load expenses. Check your connection.', 'Retry', { duration: 4000 }).onAction().subscribe(() => this.load()); },
    });
  }

  onPage(e: PageEvent): void { this.page.set(e.pageIndex); this.size.set(e.pageSize); this.load(); }

  newExpense(): void { this.editing.set(null); this.form.reset({ paymentMode: 'CASH', expenseDate: new Date() }); }

  edit(e: any): void {
    this.editing.set(e);
    this.form.patchValue({
      category: e.category ?? '', title: e.title ?? '', amount: e.amount ?? null,
      expenseDate: e.expenseDate ? new Date(e.expenseDate) : null,
      paymentMode: e.paymentMode ?? 'CASH', vendor: e.vendor ?? '', notes: e.notes ?? '',
    });
  }

  save(): void {
    if (this.form.invalid) return;
    this.saving.set(true);
    const v = this.form.getRawValue();
    const d = v.expenseDate;
    const payload: any = {
      category: v.category, title: v.title, amount: v.amount,
      expenseDate: d ? this.toIso(d) : undefined,
      paymentMode: v.paymentMode, vendor: v.vendor || undefined, notes: v.notes || undefined,
    };
    const existing = this.editing();
    const req = existing && existing.id != null
      ? this.svc.update(existing.id, payload) : this.svc.create(payload);
    req.subscribe({
      next: () => {
        this.saving.set(false);
        this.snack.open(existing ? 'Expense updated' : 'Expense created', 'OK', { duration: 2500 });
        this.newExpense();
        this.load();
      },
      error: () => { this.saving.set(false); Swal.fire('Error', 'Could not save expense', 'error'); },
    });
  }

  confirmDelete(e: any): void {
    Swal.fire({
      title: 'Delete expense?', text: `${e.title || 'This expense'} will be removed.`, icon: 'warning',
      showCancelButton: true, confirmButtonText: 'Delete', confirmButtonColor: '#d33',
    }).then((r) => {
      if (r.isConfirmed && e.id != null) {
        this.svc.remove(e.id).subscribe({
          next: () => { Swal.fire({ icon: 'success', title: 'Deleted', toast: true, position: 'top-end', timer: 2000, showConfirmButton: false }); this.load(); },
          error: () => Swal.fire('Error', 'Could not delete expense', 'error'),
        });
      }
    });
  }

  private toIso(d: Date): string {
    const y = d.getFullYear();
    const m = `${d.getMonth() + 1}`.padStart(2, '0');
    const day = `${d.getDate()}`.padStart(2, '0');
    return `${y}-${m}-${day}`;
  }
}
