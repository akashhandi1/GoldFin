-- ===================================================================
-- GoldFin ERP - Sample data (optional)
-- The default ADMIN user is created automatically by the application
-- on first startup (admin / Admin@123) - you do NOT need to insert it here.
-- Run this only if you want extra demo rows. Import AFTER schema.sql
-- (or after the app has started once and created the tables).
-- ===================================================================
USE goldfin;

INSERT INTO categories (name, description, active, created_at) VALUES
  ('Rings', 'Finger rings', 1, NOW()),
  ('Chains', 'Gold chains', 1, NOW()),
  ('Bangles', 'Bangles and bracelets', 1, NOW()),
  ('Necklaces', 'Necklace sets', 1, NOW()),
  ('Earrings', 'Ear studs and jhumkas', 1, NOW());

INSERT INTO customers (name, mobile, email, address, active, created_at) VALUES
  ('Ravi Kumar', '9876543210', 'ravi@example.com', 'MG Road, Bengaluru', 1, NOW()),
  ('Priya Sharma', '9876501234', 'priya@example.com', 'Jubilee Hills, Hyderabad', 1, NOW()),
  ('Anil Mehta', '9811122233', 'anil@example.com', 'Andheri, Mumbai', 1, NOW()),
  ('Sneha Patel', '9898989898', 'sneha@example.com', 'Satellite, Ahmedabad', 1, NOW());

INSERT INTO jewellery_items
  (name, category_id, purity, net_weight, gross_weight, selling_price, purchase_cost, stock_quantity, low_stock_threshold, location, sku, barcode, active, created_at)
VALUES
  ('Gold Ring 22K',   1, 'K22',  5.500,  5.500,  32000,  29400, 10, 2, 'Showcase A', 'GR-101', 'GR-101', 1, NOW()),
  ('Gold Chain 22K',  2, 'K22', 12.250, 12.250,  71000,  65000,  5, 2, 'Showcase B', 'GC-101', 'GC-101', 1, NOW()),
  ('Gold Bangle 22K', 3, 'K22', 18.000, 18.000, 104000,  96000,  1, 2, 'Locker 1',   'GB-101', 'GB-101', 1, NOW()),
  ('Diamond Earring', 5, 'K18',  3.200,  4.000,  48000,  41000,  3, 2, 'Showcase C', 'DE-101', 'DE-101', 1, NOW());

INSERT INTO expenses (category, title, amount, expense_date, payment_mode, vendor, created_at) VALUES
  ('Rent',        'Shop monthly rent',   45000, CURDATE(), 'BANK', 'Landlord',      NOW()),
  ('Electricity', 'Electricity bill',     6800, CURDATE(), 'UPI',  'State Power',   NOW()),
  ('Salary',      'Staff salary - June', 60000, CURDATE(), 'BANK', 'Payroll',       NOW());
