import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import Swal from 'sweetalert2';
import { CustomerService } from '../../core/data.services';
import { Customer } from '../../core/models';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatCardModule, MatTableModule, MatPaginatorModule,
    MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule, MatTooltipModule,
    MatProgressBarModule,
  ],
  template: `
    <h1 class="page-title">Customers</h1>
    <p class="page-sub">Manage your customer directory</p>

    <div class="layout">
      <div class="soft-card list-card fade-in">
        <div class="toolbar">
          <mat-form-field appearance="outline" class="search">
            <mat-label>Search customers</mat-label>
            <input matInput [value]="query()" (input)="onSearch($any($event.target).value)"
                   placeholder="Name, mobile, email" />
            <mat-icon matSuffix>search</mat-icon>
          </mat-form-field>
          <button mat-flat-button color="primary" (click)="newCustomer()">
            <mat-icon>person_add</mat-icon> New
          </button>
        </div>

        @if (loading()) { <mat-progress-bar mode="indeterminate"></mat-progress-bar> }

        <table mat-table [dataSource]="rows()" class="full-width">
          <ng-container matColumnDef="name">
            <th mat-header-cell *matHeaderCellDef>Name</th>
            <td mat-cell *matCellDef="let c">{{ c.name }}</td>
          </ng-container>
          <ng-container matColumnDef="mobile">
            <th mat-header-cell *matHeaderCellDef>Mobile</th>
            <td mat-cell *matCellDef="let c">{{ c.mobile }}</td>
          </ng-container>
          <ng-container matColumnDef="email">
            <th mat-header-cell *matHeaderCellDef>Email</th>
            <td mat-cell *matCellDef="let c">{{ c.email || '—' }}</td>
          </ng-container>
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef class="text-end">Actions</th>
            <td mat-cell *matCellDef="let c" class="text-end">
              <button mat-icon-button color="primary" matTooltip="Edit" (click)="edit(c)">
                <mat-icon>edit</mat-icon>
              </button>
              <button mat-icon-button color="warn" matTooltip="Delete" (click)="confirmDelete(c)">
                <mat-icon>delete</mat-icon>
              </button>
            </td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="cols"></tr>
          <tr mat-row *matRowDef="let row; columns: cols"></tr>
        </table>

        @if (!loading() && rows().length === 0) {
          <p class="muted empty">No customers found.</p>
        }

        <mat-paginator [length]="total()" [pageSize]="size()" [pageIndex]="page()"
                       [pageSizeOptions]="[5,10,25,50]" (page)="onPage($event)"></mat-paginator>
      </div>

      <div class="soft-card form-card glass fade-in">
        <h3>{{ editing() ? 'Edit Customer' : 'Add Customer' }}</h3>
        <form [formGroup]="form" (ngSubmit)="save()">
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Name</mat-label>
            <input matInput formControlName="name" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Mobile</mat-label>
            <input matInput formControlName="mobile" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Alternate Mobile</mat-label>
            <input matInput formControlName="alternateMobile" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Email</mat-label>
            <input matInput formControlName="email" type="email" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Address</mat-label>
            <textarea matInput formControlName="address" rows="2"></textarea>
          </mat-form-field>
          <div class="grid-2">
            <mat-form-field appearance="outline">
              <mat-label>Aadhaar</mat-label>
              <input matInput formControlName="aadhaar" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>PAN</mat-label>
              <input matInput formControlName="pan" />
            </mat-form-field>
          </div>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Notes</mat-label>
            <textarea matInput formControlName="notes" rows="2"></textarea>
          </mat-form-field>

          <div class="actions">
            <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid || saving()">
              <mat-icon>save</mat-icon> {{ editing() ? 'Update' : 'Create' }}
            </button>
            <button mat-stroked-button type="button" (click)="newCustomer()">Clear</button>
          </div>
        </form>
      </div>
    </div>
  `,
  styles: [`
    .layout { display: grid; grid-template-columns: 1fr 360px; gap: 18px; align-items: start; }
    @media (max-width: 960px) { .layout { grid-template-columns: 1fr; } }
    .toolbar { display: flex; gap: 12px; align-items: center; margin-bottom: 8px; }
    .search { flex: 1; }
    .list-card, .form-card { padding: 16px; }
    .grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
    .actions { display: flex; gap: 10px; margin-top: 8px; }
    .empty { text-align: center; padding: 24px; }
    .text-end { text-align: right; }
    table { width: 100%; }
  `],
})
export class CustomersComponent implements OnInit {
  private svc = inject(CustomerService);
  private fb = inject(FormBuilder);
  private snack = inject(MatSnackBar);

  cols = ['name', 'mobile', 'email', 'actions'];
  rows = signal<Customer[]>([]);
  total = signal(0);
  page = signal(0);
  size = signal(10);
  query = signal('');
  loading = signal(false);
  saving = signal(false);
  editing = signal<Customer | null>(null);

  private searchTimer: any;

  form = this.fb.group({
    name: ['', Validators.required],
    mobile: ['', Validators.required],
    alternateMobile: [''],
    email: ['', Validators.email],
    address: [''],
    aadhaar: [''],
    pan: [''],
    notes: [''],
  });

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading.set(true);
    this.svc.search(this.query(), this.page(), this.size()).subscribe({
      next: (res) => {
        if (!res.content.length && this.page() > 0) { this.page.set(this.page() - 1); this.load(); return; }
        this.rows.set(res.content); this.total.set(res.totalElements); this.loading.set(false);
      },
      error: () => { this.loading.set(false); this.snack.open('Could not load customers. Check your connection.', 'Retry', { duration: 4000 }).onAction().subscribe(() => this.load()); },
    });
  }

  onSearch(v: string): void {
    this.query.set(v);
    clearTimeout(this.searchTimer);
    this.searchTimer = setTimeout(() => { this.page.set(0); this.load(); }, 300);
  }

  onPage(e: PageEvent): void { this.page.set(e.pageIndex); this.size.set(e.pageSize); this.load(); }

  newCustomer(): void { this.editing.set(null); this.form.reset(); }

  edit(c: Customer): void {
    this.editing.set(c);
    this.form.patchValue({
      name: c.name, mobile: c.mobile, alternateMobile: c.alternateMobile ?? '',
      email: c.email ?? '', address: c.address ?? '', aadhaar: c.aadhaar ?? '',
      pan: c.pan ?? '', notes: c.notes ?? '',
    });
  }

  save(): void {
    if (this.form.invalid) return;
    this.saving.set(true);
    const v = this.form.getRawValue();
    const existing = this.editing();
    const payload: Customer = {
      // Preserve fields not exposed in this form (dateOfBirth, photoUrl, idProofUrl, …)
      // so editing a customer never silently wipes them.
      ...(existing ?? {}),
      name: v.name!, mobile: v.mobile!, alternateMobile: v.alternateMobile || undefined,
      email: v.email || undefined, address: v.address || undefined, aadhaar: v.aadhaar || undefined,
      pan: v.pan || undefined, notes: v.notes || undefined,
    };
    const req = existing && existing.id != null
      ? this.svc.update(existing.id, payload) : this.svc.create(payload);
    req.subscribe({
      next: () => {
        this.saving.set(false);
        this.snack.open(existing ? 'Customer updated' : 'Customer created', 'OK', { duration: 2500 });
        this.newCustomer();
        this.load();
      },
      error: () => { this.saving.set(false); Swal.fire('Error', 'Could not save customer', 'error'); },
    });
  }

  confirmDelete(c: Customer): void {
    Swal.fire({
      title: 'Delete customer?', text: `${c.name} will be removed.`, icon: 'warning',
      showCancelButton: true, confirmButtonText: 'Delete', confirmButtonColor: '#d33',
    }).then((r) => {
      if (r.isConfirmed && c.id != null) {
        this.svc.remove(c.id).subscribe({
          next: () => { Swal.fire({ icon: 'success', title: 'Deleted', toast: true, position: 'top-end', timer: 2000, showConfirmButton: false }); this.load(); },
          error: () => Swal.fire('Error', 'Could not delete customer', 'error'),
        });
      }
    });
  }
}
