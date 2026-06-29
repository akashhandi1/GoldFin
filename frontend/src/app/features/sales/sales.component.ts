import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormArray, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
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
import { SalesService, CustomerService } from '../../core/data.services';
import { Bill, BillItem, Customer, PaymentMode } from '../../core/models';

@Component({
  selector: 'app-sales',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatCardModule, MatTableModule, MatPaginatorModule,
    MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule,
    MatTooltipModule, MatChipsModule, MatProgressBarModule, MatExpansionModule,
  ],
  template: `
    <h1 class="page-title">Sales</h1>
    <p class="page-sub">Invoices and billing</p>

    <mat-expansion-panel class="soft-card new-panel fade-in" [expanded]="false">
      <mat-expansion-panel-header>
        <mat-panel-title><mat-icon class="text-gold">add_circle</mat-icon> &nbsp; New Bill</mat-panel-title>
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
            <mat-label>Gold Rate / g</mat-label>
            <input matInput type="number" formControlName="goldRatePerGram" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>GST %</mat-label>
            <input matInput type="number" formControlName="gstPercent" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Discount</mat-label>
            <input matInput type="number" formControlName="discount" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Old Gold Value</mat-label>
            <input matInput type="number" formControlName="oldGoldValue" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Paid Amount</mat-label>
            <input matInput type="number" formControlName="paidAmount" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Payment Mode</mat-label>
            <mat-select formControlName="paymentMode">
              @for (m of modes; track m) { <mat-option [value]="m">{{ m }}</mat-option> }
            </mat-select>
          </mat-form-field>
        </div>

        <h4>Items</h4>
        <div formArrayName="items">
          @for (item of items.controls; track item; let idx = $index) {
            <div class="item-row" [formGroupName]="idx">
              <mat-form-field appearance="outline" class="desc">
                <mat-label>Description</mat-label>
                <input matInput formControlName="description" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Weight (g)</mat-label>
                <input matInput type="number" formControlName="weight" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Rate / g</mat-label>
                <input matInput type="number" formControlName="ratePerGram" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Making</mat-label>
                <input matInput type="number" formControlName="makingCharges" />
              </mat-form-field>
              <mat-form-field appearance="outline" class="qty">
                <mat-label>Qty</mat-label>
                <input matInput type="number" formControlName="quantity" />
              </mat-form-field>
              <button mat-icon-button color="warn" type="button" (click)="removeItem(idx)" [disabled]="items.length === 1">
                <mat-icon>remove_circle</mat-icon>
              </button>
            </div>
          }
        </div>
        <button mat-stroked-button type="button" (click)="addItem()"><mat-icon>add</mat-icon> Add Row</button>

        <div class="total-bar">
          <span class="muted">Estimated Grand Total</span>
          <span class="total-val text-gold">{{ grandTotal() | currency:'INR':'symbol':'1.0-2' }}</span>
        </div>

        <div class="actions">
          <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid || saving()">
            <mat-icon>receipt_long</mat-icon> Create Bill
          </button>
          <button mat-stroked-button type="button" (click)="resetForm()">Reset</button>
        </div>
      </form>
    </mat-expansion-panel>

    <div class="soft-card list-card fade-in">
      <div class="toolbar">
        <mat-form-field appearance="outline" class="search">
          <mat-label>Search bills</mat-label>
          <input matInput [value]="query()" (input)="onSearch($any($event.target).value)"
                 placeholder="Invoice, customer" />
          <mat-icon matSuffix>search</mat-icon>
        </mat-form-field>
      </div>

      @if (loading()) { <mat-progress-bar mode="indeterminate"></mat-progress-bar> }

      <table mat-table [dataSource]="rows()" class="full-width">
        <ng-container matColumnDef="invoiceNumber">
          <th mat-header-cell *matHeaderCellDef>Invoice</th>
          <td mat-cell *matCellDef="let b">{{ b.invoiceNumber || ('#' + b.id) }}</td>
        </ng-container>
        <ng-container matColumnDef="customerName">
          <th mat-header-cell *matHeaderCellDef>Customer</th>
          <td mat-cell *matCellDef="let b">{{ b.customerName || '—' }}</td>
        </ng-container>
        <ng-container matColumnDef="billDate">
          <th mat-header-cell *matHeaderCellDef>Date</th>
          <td mat-cell *matCellDef="let b">{{ b.billDate ? (b.billDate | date:'mediumDate') : '—' }}</td>
        </ng-container>
        <ng-container matColumnDef="grandTotal">
          <th mat-header-cell *matHeaderCellDef class="text-end">Total</th>
          <td mat-cell *matCellDef="let b" class="text-end">{{ (b.grandTotal ?? 0) | currency:'INR':'symbol':'1.0-2' }}</td>
        </ng-container>
        <ng-container matColumnDef="status">
          <th mat-header-cell *matHeaderCellDef>Status</th>
          <td mat-cell *matCellDef="let b"><mat-chip>{{ b.status || '—' }}</mat-chip></td>
        </ng-container>
        <ng-container matColumnDef="actions">
          <th mat-header-cell *matHeaderCellDef class="text-end">Actions</th>
          <td mat-cell *matCellDef="let b" class="text-end">
            <button mat-icon-button color="primary" matTooltip="Download Invoice" (click)="invoice(b)">
              <mat-icon>download</mat-icon>
            </button>
            <button mat-icon-button color="warn" matTooltip="Cancel Bill" (click)="confirmCancel(b)">
              <mat-icon>cancel</mat-icon>
            </button>
          </td>
        </ng-container>
        <tr mat-header-row *matHeaderRowDef="cols"></tr>
        <tr mat-row *matRowDef="let row; columns: cols"></tr>
      </table>

      @if (!loading() && rows().length === 0) {
        <p class="muted empty">No bills found.</p>
      }

      <mat-paginator [length]="total()" [pageSize]="size()" [pageIndex]="page()"
                     [pageSizeOptions]="[5,10,25,50]" (page)="onPage($event)"></mat-paginator>
    </div>
  `,
  styles: [`
    .new-panel { margin-bottom: 18px; }
    .head-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 12px; }
    .item-row { display: grid; grid-template-columns: 2fr 1fr 1fr 1fr 0.7fr auto; gap: 10px; align-items: center; }
    @media (max-width: 800px) { .item-row { grid-template-columns: 1fr 1fr; } }
    .total-bar { display: flex; justify-content: flex-end; align-items: center; gap: 14px; margin: 14px 0; }
    .total-val { font-size: 22px; font-weight: 700; }
    .actions { display: flex; gap: 10px; }
    .toolbar { display: flex; gap: 12px; align-items: center; margin-bottom: 8px; }
    .search { flex: 1; max-width: 420px; }
    .list-card { padding: 16px; }
    .empty { text-align: center; padding: 24px; }
    .text-end { text-align: right; }
    h4 { margin: 12px 0 8px; }
    table { width: 100%; }
  `],
})
export class SalesComponent implements OnInit {
  private svc = inject(SalesService);
  private custSvc = inject(CustomerService);
  private fb = inject(FormBuilder);
  private snack = inject(MatSnackBar);

  cols = ['invoiceNumber', 'customerName', 'billDate', 'grandTotal', 'status', 'actions'];
  modes: PaymentMode[] = ['CASH', 'UPI', 'CARD', 'BANK', 'MIXED'];

  rows = signal<Bill[]>([]);
  customers = signal<Customer[]>([]);
  total = signal(0);
  page = signal(0);
  size = signal(10);
  query = signal('');
  loading = signal(false);
  saving = signal(false);

  private searchTimer: any;
  private formVersion = signal(0);

  form = this.fb.group({
    customerId: [null as number | null, Validators.required],
    goldRatePerGram: [0],
    gstPercent: [3],
    discount: [0],
    oldGoldValue: [0],
    paidAmount: [0],
    paymentMode: ['CASH' as PaymentMode],
    items: this.fb.array([this.buildItem()]),
  });

  grandTotal = computed(() => {
    this.formVersion();
    const v = this.form.getRawValue();
    let sub = 0;
    for (const it of v.items as any[]) {
      const weight = Number(it.weight) || 0;
      const rate = Number(it.ratePerGram) || 0;
      const making = Number(it.makingCharges) || 0;
      const qty = Number(it.quantity) || 0;
      sub += (weight * rate + making) * qty;
    }
    const discount = Number(v.discount) || 0;
    const oldGold = Number(v.oldGoldValue) || 0;
    const gstPct = Number(v.gstPercent) || 0;
    const taxable = Math.max(sub - discount - oldGold, 0);
    const gst = taxable * gstPct / 100;
    return taxable + gst;
  });

  get items(): FormArray { return this.form.get('items') as FormArray; }

  constructor() {
    this.form.valueChanges.subscribe(() => this.formVersion.update((x) => x + 1));
  }

  private buildItem(): FormGroup {
    return this.fb.group({
      description: ['', Validators.required],
      weight: [0],
      ratePerGram: [0],
      makingCharges: [0],
      quantity: [1, [Validators.required, Validators.min(1)]],
    });
  }

  ngOnInit(): void {
    this.custSvc.search('', 0, 100).subscribe((res) => this.customers.set(res.content));
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.svc.search(this.query(), this.page(), this.size()).subscribe({
      next: (res) => {
        if (!res.content.length && this.page() > 0) { this.page.set(this.page() - 1); this.load(); return; }
        this.rows.set(res.content); this.total.set(res.totalElements); this.loading.set(false);
      },
      error: () => { this.loading.set(false); this.snack.open('Could not load sales. Check your connection.', 'Retry', { duration: 4000 }).onAction().subscribe(() => this.load()); },
    });
  }

  onSearch(v: string): void {
    this.query.set(v);
    clearTimeout(this.searchTimer);
    this.searchTimer = setTimeout(() => { this.page.set(0); this.load(); }, 300);
  }

  onPage(e: PageEvent): void { this.page.set(e.pageIndex); this.size.set(e.pageSize); this.load(); }

  addItem(): void { this.items.push(this.buildItem()); }
  removeItem(i: number): void { if (this.items.length > 1) this.items.removeAt(i); }

  resetForm(): void {
    this.form.reset({ goldRatePerGram: 0, gstPercent: 3, discount: 0, oldGoldValue: 0, paidAmount: 0, paymentMode: 'CASH' });
    this.items.clear();
    this.items.push(this.buildItem());
  }

  submit(): void {
    if (this.form.invalid) return;
    this.saving.set(true);
    const v = this.form.getRawValue();
    const items: BillItem[] = (v.items as any[]).map((it) => ({
      description: it.description,
      weight: Number(it.weight) || undefined,
      ratePerGram: Number(it.ratePerGram) || undefined,
      makingCharges: Number(it.makingCharges) || undefined,
      quantity: Number(it.quantity) || 1,
    }));
    const payload: Bill = {
      customerId: v.customerId ?? undefined,
      goldRatePerGram: Number(v.goldRatePerGram) || undefined,
      gstPercent: Number(v.gstPercent) || undefined,
      discount: Number(v.discount) || undefined,
      oldGoldValue: Number(v.oldGoldValue) || undefined,
      paidAmount: Number(v.paidAmount) || undefined,
      paymentMode: v.paymentMode ?? undefined,
      items,
    };
    this.svc.create(payload).subscribe({
      next: () => {
        this.saving.set(false);
        Swal.fire({ icon: 'success', title: 'Bill created', toast: true, position: 'top-end', timer: 2000, showConfirmButton: false });
        this.resetForm();
        this.load();
      },
      error: () => { this.saving.set(false); Swal.fire('Error', 'Could not create bill', 'error'); },
    });
  }

  invoice(b: Bill): void {
    if (b.id == null) return;
    this.svc.downloadInvoice(b.id).subscribe({
      next: (blob) => this.saveBlob(blob, (b.invoiceNumber || ('invoice-' + b.id)) + '.pdf'),
      error: () => Swal.fire('Error', 'Could not download invoice', 'error'),
    });
  }

  confirmCancel(b: Bill): void {
    Swal.fire({
      title: 'Cancel bill?', text: `${b.invoiceNumber || ('#' + b.id)} will be cancelled.`, icon: 'warning',
      showCancelButton: true, confirmButtonText: 'Cancel Bill', confirmButtonColor: '#d33',
    }).then((r) => {
      if (r.isConfirmed && b.id != null) {
        this.svc.cancel(b.id).subscribe({
          next: () => { this.snack.open('Bill cancelled', 'OK', { duration: 2500 }); this.load(); },
          error: () => Swal.fire('Error', 'Could not cancel bill', 'error'),
        });
      }
    });
  }

  private saveBlob(blob: Blob, filename: string): void {
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url; a.download = filename; a.click();
    URL.revokeObjectURL(url);
  }
}
