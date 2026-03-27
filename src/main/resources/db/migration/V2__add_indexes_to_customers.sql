-- Thêm index cho bảng đã tồn tại
CREATE INDEX idx_customer_phone ON customers(phone);
CREATE INDEX idx_customer_name ON customers(full_name);
CREATE INDEX idx_customer_province ON customers(province);