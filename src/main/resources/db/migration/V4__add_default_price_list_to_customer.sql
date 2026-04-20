-- =============================================
-- V4: Add default price list reference to customer
-- =============================================

ALTER TABLE customer ADD COLUMN IF NOT EXISTS default_price_list_id UUID;

COMMENT ON COLUMN customer.default_price_list_id IS 'Reference to price_list in product-service. Resolved at POS terminal for customer-specific pricing.';
