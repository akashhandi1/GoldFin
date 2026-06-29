-- ===================================================================
-- GoldFin ERP - MySQL schema (reference / manual import)
-- NOTE: With spring.jpa.hibernate.ddl-auto=update the application creates
--       and migrates these tables automatically on startup. Use this file
--       only if you prefer to provision the schema manually.
-- ===================================================================
CREATE DATABASE IF NOT EXISTS goldfin
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE goldfin;

-- ---------------- Users ----------------
CREATE TABLE IF NOT EXISTS users (
  id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
  username           VARCHAR(60) NOT NULL UNIQUE,
  password           VARCHAR(255) NOT NULL,
  full_name          VARCHAR(120),
  email              VARCHAR(120),
  phone              VARCHAR(20),
  role               VARCHAR(20) NOT NULL DEFAULT 'STAFF',
  enabled            BIT NOT NULL DEFAULT 1,
  last_login         DATETIME,
  reset_token        VARCHAR(120),
  reset_token_expiry DATETIME,
  avatar_url         VARCHAR(255),
  created_at         DATETIME,
  updated_at         DATETIME,
  created_by         VARCHAR(80),
  updated_by         VARCHAR(80),
  INDEX idx_user_email (email)
) ENGINE=InnoDB;

-- ---------------- Customers ----------------
CREATE TABLE IF NOT EXISTS customers (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  name             VARCHAR(120) NOT NULL,
  mobile           VARCHAR(20) NOT NULL,
  alternate_mobile VARCHAR(20),
  email            VARCHAR(120),
  address          VARCHAR(400),
  aadhaar          VARCHAR(20),
  pan              VARCHAR(20),
  date_of_birth    DATE,
  photo_url        VARCHAR(255),
  id_proof_url     VARCHAR(255),
  notes            VARCHAR(500),
  active           BIT NOT NULL DEFAULT 1,
  created_at       DATETIME,
  updated_at       DATETIME,
  created_by       VARCHAR(80),
  updated_by       VARCHAR(80),
  INDEX idx_customer_mobile (mobile),
  INDEX idx_customer_name (name)
) ENGINE=InnoDB;

-- ---------------- Categories ----------------
CREATE TABLE IF NOT EXISTS categories (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(80) NOT NULL,
  description VARCHAR(250),
  parent_id   BIGINT,
  active      BIT NOT NULL DEFAULT 1,
  created_at  DATETIME,
  updated_at  DATETIME,
  created_by  VARCHAR(80),
  updated_by  VARCHAR(80),
  CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES categories (id)
) ENGINE=InnoDB;

-- ---------------- Jewellery items ----------------
CREATE TABLE IF NOT EXISTS jewellery_items (
  id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
  name                VARCHAR(150) NOT NULL,
  category_id         BIGINT,
  purity              VARCHAR(12) NOT NULL DEFAULT 'K22',
  gross_weight        DECIMAL(12,3) DEFAULT 0,
  net_weight          DECIMAL(12,3) DEFAULT 0,
  stone_weight        DECIMAL(12,3) DEFAULT 0,
  making_charges      DECIMAL(12,2) DEFAULT 0,
  wastage_percent     DECIMAL(6,2) DEFAULT 0,
  hallmark_number     VARCHAR(60),
  sku                 VARCHAR(60) UNIQUE,
  barcode             VARCHAR(120),
  qr_code             VARCHAR(120),
  supplier            VARCHAR(120),
  purchase_cost       DECIMAL(14,2) DEFAULT 0,
  selling_price       DECIMAL(14,2) DEFAULT 0,
  stock_quantity      INT NOT NULL DEFAULT 0,
  low_stock_threshold INT NOT NULL DEFAULT 2,
  location            VARCHAR(100),
  image_url           VARCHAR(255),
  active              BIT NOT NULL DEFAULT 1,
  created_at          DATETIME,
  updated_at          DATETIME,
  created_by          VARCHAR(80),
  updated_by          VARCHAR(80),
  INDEX idx_item_name (name),
  CONSTRAINT fk_item_category FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE=InnoDB;

-- ---------------- Bills ----------------
CREATE TABLE IF NOT EXISTS bills (
  id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
  invoice_number       VARCHAR(40) NOT NULL UNIQUE,
  customer_id          BIGINT,
  bill_date            DATE NOT NULL,
  gold_rate_per_gram   DECIMAL(12,2) DEFAULT 0,
  sub_total            DECIMAL(14,2) DEFAULT 0,
  making_charges_total DECIMAL(14,2) DEFAULT 0,
  discount             DECIMAL(14,2) DEFAULT 0,
  gst_percent          DECIMAL(6,2) DEFAULT 0,
  gst_amount           DECIMAL(14,2) DEFAULT 0,
  old_gold_value       DECIMAL(14,2) DEFAULT 0,
  grand_total          DECIMAL(14,2) DEFAULT 0,
  paid_amount          DECIMAL(14,2) DEFAULT 0,
  balance              DECIMAL(14,2) DEFAULT 0,
  payment_mode         VARCHAR(16),
  status               VARCHAR(20),
  notes                VARCHAR(500),
  created_at           DATETIME,
  updated_at           DATETIME,
  created_by           VARCHAR(80),
  updated_by           VARCHAR(80),
  INDEX idx_bill_date (bill_date),
  CONSTRAINT fk_bill_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bill_items (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  bill_id           BIGINT NOT NULL,
  jewellery_item_id BIGINT,
  description       VARCHAR(200) NOT NULL,
  purity            VARCHAR(12),
  weight            DECIMAL(12,3) DEFAULT 0,
  rate_per_gram     DECIMAL(12,2) DEFAULT 0,
  making_charges    DECIMAL(12,2) DEFAULT 0,
  quantity          INT NOT NULL DEFAULT 1,
  line_total        DECIMAL(14,2) DEFAULT 0,
  created_at        DATETIME,
  updated_at        DATETIME,
  created_by        VARCHAR(80),
  updated_by        VARCHAR(80),
  CONSTRAINT fk_billitem_bill FOREIGN KEY (bill_id) REFERENCES bills (id) ON DELETE CASCADE,
  CONSTRAINT fk_billitem_item FOREIGN KEY (jewellery_item_id) REFERENCES jewellery_items (id)
) ENGINE=InnoDB;

-- ---------------- Gold loans ----------------
CREATE TABLE IF NOT EXISTS gold_loans (
  id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
  loan_number            VARCHAR(40) NOT NULL UNIQUE,
  customer_id            BIGINT NOT NULL,
  gold_type              VARCHAR(80),
  purity                 VARCHAR(12),
  weight                 DECIMAL(12,3) DEFAULT 0,
  ornament_description   VARCHAR(400),
  photo_url              VARCHAR(255),
  current_gold_rate      DECIMAL(12,2) DEFAULT 0,
  loan_amount            DECIMAL(14,2) NOT NULL DEFAULT 0,
  interest_rate_percent  DECIMAL(6,2) DEFAULT 0,
  loan_date              DATE NOT NULL,
  due_date               DATE,
  duration_days          INT,
  frequency              VARCHAR(16),
  custom_interval_days   INT,
  status                 VARCHAR(16),
  outstanding_principal  DECIMAL(14,2) DEFAULT 0,
  total_interest_accrued DECIMAL(14,2) DEFAULT 0,
  total_paid             DECIMAL(14,2) DEFAULT 0,
  penalty_amount         DECIMAL(14,2) DEFAULT 0,
  release_date           DATE,
  release_certificate_no VARCHAR(40),
  created_at             DATETIME,
  updated_at             DATETIME,
  created_by             VARCHAR(80),
  updated_by             VARCHAR(80),
  INDEX idx_loan_due (due_date),
  CONSTRAINT fk_loan_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS loan_installments (
  id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
  loan_id            BIGINT NOT NULL,
  installment_number INT NOT NULL,
  due_date           DATE NOT NULL,
  principal_due      DECIMAL(14,2) DEFAULT 0,
  interest_due       DECIMAL(14,2) DEFAULT 0,
  total_due          DECIMAL(14,2) DEFAULT 0,
  paid_amount        DECIMAL(14,2) DEFAULT 0,
  penalty            DECIMAL(14,2) DEFAULT 0,
  remaining_balance  DECIMAL(14,2) DEFAULT 0,
  status             VARCHAR(12),
  created_at         DATETIME,
  updated_at         DATETIME,
  created_by         VARCHAR(80),
  updated_by         VARCHAR(80),
  CONSTRAINT fk_installment_loan FOREIGN KEY (loan_id) REFERENCES gold_loans (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS loan_payments (
  id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
  loan_id             BIGINT NOT NULL,
  receipt_number      VARCHAR(40) NOT NULL UNIQUE,
  payment_date        DATE NOT NULL,
  amount              DECIMAL(14,2) NOT NULL DEFAULT 0,
  principal_component DECIMAL(14,2) DEFAULT 0,
  interest_component  DECIMAL(14,2) DEFAULT 0,
  penalty_component   DECIMAL(14,2) DEFAULT 0,
  payment_type        VARCHAR(20),
  payment_mode        VARCHAR(16),
  balance_after       DECIMAL(14,2) DEFAULT 0,
  notes               VARCHAR(400),
  created_at          DATETIME,
  updated_at          DATETIME,
  created_by          VARCHAR(80),
  updated_by          VARCHAR(80),
  CONSTRAINT fk_payment_loan FOREIGN KEY (loan_id) REFERENCES gold_loans (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------- Expenses ----------------
CREATE TABLE IF NOT EXISTS expenses (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  category     VARCHAR(60) NOT NULL,
  title        VARCHAR(150) NOT NULL,
  amount       DECIMAL(14,2) NOT NULL DEFAULT 0,
  expense_date DATE NOT NULL,
  payment_mode VARCHAR(16),
  vendor       VARCHAR(120),
  notes        VARCHAR(400),
  created_at   DATETIME,
  updated_at   DATETIME,
  created_by   VARCHAR(80),
  updated_by   VARCHAR(80),
  INDEX idx_expense_date (expense_date)
) ENGINE=InnoDB;

-- ---------------- Audit logs ----------------
CREATE TABLE IF NOT EXISTS audit_logs (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  username    VARCHAR(80),
  action      VARCHAR(60) NOT NULL,
  entity_type VARCHAR(60),
  entity_id   VARCHAR(40),
  details     VARCHAR(1000),
  ip_address  VARCHAR(60),
  timestamp   DATETIME NOT NULL,
  INDEX idx_audit_time (timestamp),
  INDEX idx_audit_user (username)
) ENGINE=InnoDB;
