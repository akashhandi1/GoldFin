export type Role = 'ADMIN' | 'OWNER' | 'MANAGER' | 'STAFF' | 'ACCOUNTANT' | 'VIEWER';

export interface UserResponse {
  id: number;
  username: string;
  fullName?: string;
  email?: string;
  phone?: string;
  role: Role;
  enabled: boolean;
  avatarUrl?: string;
  lastLogin?: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInMs: number;
  user: UserResponse;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface Customer {
  id?: number;
  name: string;
  mobile: string;
  alternateMobile?: string;
  email?: string;
  address?: string;
  aadhaar?: string;
  pan?: string;
  dateOfBirth?: string;
  photoUrl?: string;
  idProofUrl?: string;
  notes?: string;
  active?: boolean;
  createdAt?: string;
}

export type Purity = 'K24' | 'K22' | 'K18' | 'K14' | 'SILVER' | 'OTHER';

export interface JewelleryItem {
  id?: number;
  name: string;
  categoryId?: number;
  categoryName?: string;
  purity: Purity;
  grossWeight?: number;
  netWeight?: number;
  stoneWeight?: number;
  makingCharges?: number;
  wastagePercent?: number;
  hallmarkNumber?: string;
  sku?: string;
  barcode?: string;
  qrCode?: string;
  supplier?: string;
  purchaseCost?: number;
  sellingPrice?: number;
  stockQuantity?: number;
  lowStockThreshold?: number;
  location?: string;
  imageUrl?: string;
  lowStock?: boolean;
  createdAt?: string;
}

export interface Category {
  id?: number;
  name: string;
  description?: string;
  parentId?: number;
  parentName?: string;
  active?: boolean;
}

export type PaymentMode = 'CASH' | 'UPI' | 'CARD' | 'BANK' | 'MIXED';

export interface BillItem {
  id?: number;
  jewelleryItemId?: number;
  description: string;
  purity?: Purity;
  weight?: number;
  ratePerGram?: number;
  makingCharges?: number;
  quantity: number;
  lineTotal?: number;
}

export interface Bill {
  id?: number;
  invoiceNumber?: string;
  customerId?: number;
  customerName?: string;
  billDate?: string;
  goldRatePerGram?: number;
  subTotal?: number;
  makingChargesTotal?: number;
  discount?: number;
  gstPercent?: number;
  gstAmount?: number;
  oldGoldValue?: number;
  grandTotal?: number;
  paidAmount?: number;
  balance?: number;
  paymentMode?: PaymentMode;
  status?: string;
  notes?: string;
  items: BillItem[];
  createdAt?: string;
}

export type InstallmentFrequency = 'WEEKLY' | 'FORTNIGHTLY' | 'MONTHLY' | 'QUARTERLY' | 'CUSTOM';

export interface GoldLoan {
  id?: number;
  loanNumber?: string;
  customerId: number;
  customerName?: string;
  goldType?: string;
  purity?: Purity;
  weight?: number;
  ornamentDescription?: string;
  photoUrl?: string;
  currentGoldRate?: number;
  loanAmount: number;
  interestRatePercent: number;
  loanDate?: string;
  dueDate?: string;
  durationDays?: number;
  frequency?: InstallmentFrequency;
  customIntervalDays?: number;
  status?: string;
  outstandingPrincipal?: number;
  totalInterestAccrued?: number;
  totalPaid?: number;
  penaltyAmount?: number;
  releaseDate?: string;
  releaseCertificateNo?: string;
  installments?: any[];
  payments?: any[];
}

export interface DashboardSummary {
  todaySales: number;
  todayLoanDisbursed: number;
  todayCollections: number;
  todayProfit: number;
  monthlyRevenue: number;
  outstandingLoans: number;
  goldStockValue: number;
  goldStockWeight: number;
  activeLoans: number;
  overdueLoans: number;
  todayBillCount: number;
  newCustomersThisMonth: number;
  recentCustomers: { name: string; mobile: string }[];
  recentBills: { invoiceNumber: string; customerName: string; amount: number }[];
  upcomingDueLoans: { loanNumber: string; customerName: string; dueDate: string; outstanding: number }[];
  lowStockItems: { name: string; sku: string; stock: number }[];
  dailySales: { label: string; value: number }[];
  monthlyRevenueSeries: { label: string; value: number }[];
  collectionTrend: { label: string; value: number }[];
  expenseBreakdown: { category: string; amount: number }[];
}
