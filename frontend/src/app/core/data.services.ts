import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import {
  Bill, Category, Customer, DashboardSummary, GoldLoan, JewelleryItem, PageResponse,
} from './models';

const API = environment.apiUrl;

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private http = inject(HttpClient);
  search(q = '', page = 0, size = 10) {
    return this.http.get<PageResponse<Customer>>(`${API}/customers`, { params: { q, page, size } });
  }
  get(id: number) { return this.http.get<Customer>(`${API}/customers/${id}`); }
  create(c: Customer) { return this.http.post<Customer>(`${API}/customers`, c); }
  update(id: number, c: Customer) { return this.http.put<Customer>(`${API}/customers/${id}`, c); }
  remove(id: number) { return this.http.delete(`${API}/customers/${id}`); }
  recent() { return this.http.get<Customer[]>(`${API}/customers/recent`); }
  ledger(id: number) { return this.http.get<any>(`${API}/customers/${id}/ledger`); }
}

@Injectable({ providedIn: 'root' })
export class InventoryService {
  private http = inject(HttpClient);
  search(q = '', page = 0, size = 10) {
    return this.http.get<PageResponse<JewelleryItem>>(`${API}/inventory`, { params: { q, page, size } });
  }
  get(id: number) { return this.http.get<JewelleryItem>(`${API}/inventory/${id}`); }
  create(i: JewelleryItem) { return this.http.post<JewelleryItem>(`${API}/inventory`, i); }
  update(id: number, i: JewelleryItem) { return this.http.put<JewelleryItem>(`${API}/inventory/${id}`, i); }
  remove(id: number) { return this.http.delete(`${API}/inventory/${id}`); }
  lowStock() { return this.http.get<JewelleryItem[]>(`${API}/inventory/low-stock`); }
  summary() { return this.http.get<any>(`${API}/inventory/summary`); }
  qrCodeUrl(id: number) { return `${API}/inventory/${id}/qrcode`; }
  barcodeUrl(id: number) { return `${API}/inventory/${id}/barcode`; }
}

@Injectable({ providedIn: 'root' })
export class CategoryService {
  private http = inject(HttpClient);
  list() { return this.http.get<Category[]>(`${API}/categories`); }
  create(c: Category) { return this.http.post<Category>(`${API}/categories`, c); }
  update(id: number, c: Category) { return this.http.put<Category>(`${API}/categories/${id}`, c); }
  remove(id: number) { return this.http.delete(`${API}/categories/${id}`); }
}

@Injectable({ providedIn: 'root' })
export class SalesService {
  private http = inject(HttpClient);
  search(q = '', page = 0, size = 10) {
    return this.http.get<PageResponse<Bill>>(`${API}/sales`, { params: { q, page, size } });
  }
  get(id: number) { return this.http.get<Bill>(`${API}/sales/${id}`); }
  create(b: Bill) { return this.http.post<Bill>(`${API}/sales`, b); }
  cancel(id: number) { return this.http.post<Bill>(`${API}/sales/${id}/cancel`, {}); }
  recent() { return this.http.get<Bill[]>(`${API}/sales/recent`); }
  downloadInvoice(id: number) { return this.http.get(`${API}/sales/${id}/invoice`, { responseType: 'blob' }); }
}

@Injectable({ providedIn: 'root' })
export class LoanService {
  private http = inject(HttpClient);
  search(q = '', page = 0, size = 10) {
    return this.http.get<PageResponse<GoldLoan>>(`${API}/loans`, { params: { q, page, size } });
  }
  get(id: number) { return this.http.get<GoldLoan>(`${API}/loans/${id}`); }
  create(l: GoldLoan) { return this.http.post<GoldLoan>(`${API}/loans`, l); }
  pay(id: number, payment: any) { return this.http.post<GoldLoan>(`${API}/loans/${id}/payments`, payment); }
  release(id: number) { return this.http.post<GoldLoan>(`${API}/loans/${id}/release`, {}); }
  alerts() { return this.http.get<any>(`${API}/loans/alerts`); }
  downloadReceipt(loanId: number, paymentId: number) {
    return this.http.get(`${API}/loans/${loanId}/payments/${paymentId}/receipt`, { responseType: 'blob' });
  }
}

@Injectable({ providedIn: 'root' })
export class ExpenseService {
  private http = inject(HttpClient);
  list(page = 0, size = 10) {
    return this.http.get<PageResponse<any>>(`${API}/expenses`, { params: { page, size } });
  }
  create(e: any) { return this.http.post<any>(`${API}/expenses`, e); }
  update(id: number, e: any) { return this.http.put<any>(`${API}/expenses/${id}`, e); }
  remove(id: number) { return this.http.delete(`${API}/expenses/${id}`); }
  summary() { return this.http.get<any>(`${API}/expenses/summary`); }
}

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private http = inject(HttpClient);
  summary() { return this.http.get<DashboardSummary>(`${API}/dashboard/summary`); }
}

@Injectable({ providedIn: 'root' })
export class ReportService {
  private http = inject(HttpClient);
  sales(start?: string, end?: string) { return this.http.get<any>(`${API}/reports/sales`, { params: this.range(start, end) }); }
  collection(start?: string, end?: string) { return this.http.get<any>(`${API}/reports/collection`, { params: this.range(start, end) }); }
  expense(start?: string, end?: string) { return this.http.get<any>(`${API}/reports/expense`, { params: this.range(start, end) }); }
  gst(start?: string, end?: string) { return this.http.get<any>(`${API}/reports/gst`, { params: this.range(start, end) }); }
  profit(start?: string, end?: string) { return this.http.get<any>(`${API}/reports/profit`, { params: this.range(start, end) }); }
  outstanding() { return this.http.get<any>(`${API}/reports/outstanding`); }
  private range(start?: string, end?: string): any {
    const p: any = {};
    if (start) p.start = start;
    if (end) p.end = end;
    return p;
  }
}
