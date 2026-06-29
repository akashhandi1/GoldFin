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
import { MatSnackBar } from '@angular/material/snack-bar';
import Swal from 'sweetalert2';
import { InventoryService, CategoryService } from '../../core/data.services';
import { JewelleryItem, Category, Purity } from '../../core/models';

@Component({
  selector: 'app-inventory',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatCardModule, MatTableModule, MatPaginatorModule,
    MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule,
    MatTooltipModule, MatChipsModule, MatProgressBarModule,
  ],
  template: `
    <h1 class="page-title">Inventory</h1>
    <p class="page-sub">Jewellery items and stock</p>

    <div class="layout">
      <div class="soft-card list-card fade-in">
        <div class="toolbar">
          <mat-form-field appearance="outline" class="search">
            <mat-label>Search items</mat-label>
            <input matInput [value]="query()" (input)="onSearch($any($event.target).value)"
                   placeholder="Name, SKU, supplier" />
            <mat-icon matSuffix>search</mat-icon>
          </mat-form-field>
          <button mat-flat-button color="primary" (click)="newItem()">
            <mat-icon>add</mat-icon> New
          </button>
        </div>

        @if (loading()) { <mat-progress-bar mode="indeterminate"></mat-progress-bar> }

        <table mat-table [dataSource]="rows()" class="full-width">
          <ng-container matColumnDef="name">
            <th mat-header-cell *matHeaderCellDef>Name</th>
            <td mat-cell *matCellDef="let i">{{ i.name }}</td>
          </ng-container>
          <ng-container matColumnDef="sku">
            <th mat-header-cell *matHeaderCellDef>SKU / Barcode</th>
            <td mat-cell *matCellDef="let i">
              <div>{{ i.sku || '—' }}</div>
              <small class="muted">{{ i.barcode || '' }}</small>
            </td>
          </ng-container>
          <ng-container matColumnDef="purity">
            <th mat-header-cell *matHeaderCellDef>Purity</th>
            <td mat-cell *matCellDef="let i">{{ i.purity }}</td>
          </ng-container>
          <ng-container matColumnDef="netWeight">
            <th mat-header-cell *matHeaderCellDef class="text-end">Net Wt (g)</th>
            <td mat-cell *matCellDef="let i" class="text-end">{{ i.netWeight ?? '—' }}</td>
          </ng-container>
          <ng-container matColumnDef="sellingPrice">
            <th mat-header-cell *matHeaderCellDef class="text-end">Price</th>
            <td mat-cell *matCellDef="let i" class="text-end">
              {{ i.sellingPrice != null ? (i.sellingPrice | currency:'INR':'symbol':'1.0-2') : '—' }}
            </td>
          </ng-container>
          <ng-container matColumnDef="stockQuantity">
            <th mat-header-cell *matHeaderCellDef class="text-end">Stock</th>
            <td mat-cell *matCellDef="let i" class="text-end">
              {{ i.stockQuantity ?? 0 }}
              @if (i.lowStock) {
                <mat-chip class="low-chip">Low</mat-chip>
              }
            </td>
          </ng-container>
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef class="text-end">Actions</th>
            <td mat-cell *matCellDef="let i" class="text-end">
              <button mat-icon-button matTooltip="SKU/Barcode" (click)="showCodes(i)">
                <mat-icon>qr_code_2</mat-icon>
              </button>
              <button mat-icon-button color="primary" matTooltip="Edit" (click)="edit(i)">
                <mat-icon>edit</mat-icon>
              </button>
              <button mat-icon-button color="warn" matTooltip="Delete" (click)="confirmDelete(i)">
                <mat-icon>delete</mat-icon>
              </button>
            </td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="cols"></tr>
          <tr mat-row *matRowDef="let row; columns: cols"></tr>
        </table>

        @if (!loading() && rows().length === 0) {
          <p class="muted empty">No items found.</p>
        }

        <mat-paginator [length]="total()" [pageSize]="size()" [pageIndex]="page()"
                       [pageSizeOptions]="[5,10,25,50]" (page)="onPage($event)"></mat-paginator>
      </div>

      <div class="soft-card form-card glass fade-in">
        <h3>{{ editing() ? 'Edit Item' : 'Add Item' }}</h3>
        <form [formGroup]="form" (ngSubmit)="save()">
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Name</mat-label>
            <input matInput formControlName="name" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Category</mat-label>
            <mat-select formControlName="categoryId">
              <mat-option [value]="null">— None —</mat-option>
              @for (cat of categories(); track cat.id) {
                <mat-option [value]="cat.id">{{ cat.name }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Purity</mat-label>
            <mat-select formControlName="purity">
              @for (p of purities; track p) {
                <mat-option [value]="p">{{ p }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <div class="grid-2">
            <mat-form-field appearance="outline">
              <mat-label>Gross Wt (g)</mat-label>
              <input matInput type="number" formControlName="grossWeight" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Net Wt (g)</mat-label>
              <input matInput type="number" formControlName="netWeight" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Making Charges</mat-label>
              <input matInput type="number" formControlName="makingCharges" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Selling Price</mat-label>
              <input matInput type="number" formControlName="sellingPrice" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>SKU</mat-label>
              <input matInput formControlName="sku" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Barcode</mat-label>
              <input matInput formControlName="barcode" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Stock Qty</mat-label>
              <input matInput type="number" formControlName="stockQuantity" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Low Stock At</mat-label>
              <input matInput type="number" formControlName="lowStockThreshold" />
            </mat-form-field>
          </div>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Supplier</mat-label>
            <input matInput formControlName="supplier" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Location</mat-label>
            <input matInput formControlName="location" />
          </mat-form-field>

          <div class="actions">
            <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid || saving()">
              <mat-icon>save</mat-icon> {{ editing() ? 'Update' : 'Create' }}
            </button>
            <button mat-stroked-button type="button" (click)="newItem()">Clear</button>
          </div>
        </form>
      </div>
    </div>
  `,
  styles: [`
    .layout { display: grid; grid-template-columns: 1fr 380px; gap: 18px; align-items: start; }
    @media (max-width: 1000px) { .layout { grid-template-columns: 1fr; } }
    .toolbar { display: flex; gap: 12px; align-items: center; margin-bottom: 8px; }
    .search { flex: 1; }
    .list-card, .form-card { padding: 16px; }
    .grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
    .actions { display: flex; gap: 10px; margin-top: 8px; }
    .empty { text-align: center; padding: 24px; }
    .text-end { text-align: right; }
    .low-chip { background: #ffe0e0 !important; color: #c62828 !important; font-size: 11px; margin-left: 6px; min-height: 22px; }
    table { width: 100%; }
  `],
})
export class InventoryComponent implements OnInit {
  private svc = inject(InventoryService);
  private catSvc = inject(CategoryService);
  private fb = inject(FormBuilder);
  private snack = inject(MatSnackBar);

  cols = ['name', 'sku', 'purity', 'netWeight', 'sellingPrice', 'stockQuantity', 'actions'];
  purities: Purity[] = ['K24', 'K22', 'K18', 'K14', 'SILVER', 'OTHER'];

  rows = signal<JewelleryItem[]>([]);
  categories = signal<Category[]>([]);
  total = signal(0);
  page = signal(0);
  size = signal(10);
  query = signal('');
  loading = signal(false);
  saving = signal(false);
  editing = signal<JewelleryItem | null>(null);

  private searchTimer: any;

  form = this.fb.group({
    name: ['', Validators.required],
    categoryId: [null as number | null],
    purity: ['K22' as Purity, Validators.required],
    grossWeight: [null as number | null],
    netWeight: [null as number | null],
    makingCharges: [null as number | null],
    sellingPrice: [null as number | null],
    sku: [''],
    barcode: [''],
    stockQuantity: [null as number | null],
    lowStockThreshold: [null as number | null],
    supplier: [''],
    location: [''],
  });

  ngOnInit(): void {
    this.catSvc.list().subscribe((c) => this.categories.set(c));
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.svc.search(this.query(), this.page(), this.size()).subscribe({
      next: (res) => {
        if (!res.content.length && this.page() > 0) { this.page.set(this.page() - 1); this.load(); return; }
        this.rows.set(res.content); this.total.set(res.totalElements); this.loading.set(false);
      },
      error: () => { this.loading.set(false); this.snack.open('Could not load inventory. Check your connection.', 'Retry', { duration: 4000 }).onAction().subscribe(() => this.load()); },
    });
  }

  onSearch(v: string): void {
    this.query.set(v);
    clearTimeout(this.searchTimer);
    this.searchTimer = setTimeout(() => { this.page.set(0); this.load(); }, 300);
  }

  onPage(e: PageEvent): void { this.page.set(e.pageIndex); this.size.set(e.pageSize); this.load(); }

  newItem(): void { this.editing.set(null); this.form.reset({ purity: 'K22' }); }

  edit(i: JewelleryItem): void {
    this.editing.set(i);
    this.form.patchValue({
      name: i.name, categoryId: i.categoryId ?? null, purity: i.purity,
      grossWeight: i.grossWeight ?? null, netWeight: i.netWeight ?? null,
      makingCharges: i.makingCharges ?? null, sellingPrice: i.sellingPrice ?? null,
      sku: i.sku ?? '', barcode: i.barcode ?? '', stockQuantity: i.stockQuantity ?? null,
      lowStockThreshold: i.lowStockThreshold ?? null, supplier: i.supplier ?? '', location: i.location ?? '',
    });
  }

  showCodes(i: JewelleryItem): void {
    Swal.fire({
      title: i.name,
      html: `<p><strong>SKU:</strong> ${i.sku || '—'}</p><p><strong>Barcode:</strong> ${i.barcode || '—'}</p>`,
      icon: 'info',
    });
  }

  save(): void {
    if (this.form.invalid) return;
    this.saving.set(true);
    const v = this.form.getRawValue();
    const existing = this.editing();
    const payload: JewelleryItem = {
      // Preserve fields not exposed in this form (hallmarkNumber, stoneWeight, … )
      // so editing an item never silently wipes them.
      ...(existing ?? {}),
      name: v.name!, purity: v.purity!,
      categoryId: v.categoryId ?? undefined,
      grossWeight: v.grossWeight ?? undefined,
      netWeight: v.netWeight ?? undefined,
      makingCharges: v.makingCharges ?? undefined,
      sellingPrice: v.sellingPrice ?? undefined,
      sku: v.sku || undefined,
      barcode: v.barcode || undefined,
      stockQuantity: v.stockQuantity ?? undefined,
      lowStockThreshold: v.lowStockThreshold ?? undefined,
      supplier: v.supplier || undefined,
      location: v.location || undefined,
    };
    const req = existing && existing.id != null
      ? this.svc.update(existing.id, payload) : this.svc.create(payload);
    req.subscribe({
      next: () => {
        this.saving.set(false);
        this.snack.open(existing ? 'Item updated' : 'Item created', 'OK', { duration: 2500 });
        this.newItem();
        this.load();
      },
      error: () => { this.saving.set(false); Swal.fire('Error', 'Could not save item', 'error'); },
    });
  }

  confirmDelete(i: JewelleryItem): void {
    Swal.fire({
      title: 'Delete item?', text: `${i.name} will be removed.`, icon: 'warning',
      showCancelButton: true, confirmButtonText: 'Delete', confirmButtonColor: '#d33',
    }).then((r) => {
      if (r.isConfirmed && i.id != null) {
        this.svc.remove(i.id).subscribe({
          next: () => { Swal.fire({ icon: 'success', title: 'Deleted', toast: true, position: 'top-end', timer: 2000, showConfirmButton: false }); this.load(); },
          error: () => Swal.fire('Error', 'Could not delete item', 'error'),
        });
      }
    });
  }
}
