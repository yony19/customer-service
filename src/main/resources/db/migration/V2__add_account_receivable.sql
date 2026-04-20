-- =========================================================
-- ACCOUNT RECEIVABLE & RECEIVABLE PAYMENTS
-- Credit sales / Accounts Receivable management
-- =========================================================

-- Add credit config fields to customer table
ALTER TABLE customer ADD COLUMN IF NOT EXISTS credit_limit NUMERIC(15,2) DEFAULT 0;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS credit_balance NUMERIC(15,2) DEFAULT 0;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS credit_status VARCHAR(20) DEFAULT 'NONE';
ALTER TABLE customer ADD COLUMN IF NOT EXISTS payment_terms_days INTEGER DEFAULT 0;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS credit_approved_by UUID;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS credit_approved_at TIMESTAMP;

ALTER TABLE customer ADD CONSTRAINT chk_customer_credit_status
    CHECK (credit_status IN ('NONE', 'APPROVED', 'SUSPENDED', 'REVOKED'));

-- Accounts Receivable
CREATE TABLE IF NOT EXISTS account_receivable (
    id UUID PRIMARY KEY,
    company_id UUID NOT NULL,
    customer_id UUID NOT NULL REFERENCES customer(id),
    sale_ticket_id UUID,
    ticket_code VARCHAR(50),

    invoice_date DATE NOT NULL,
    due_date DATE NOT NULL,

    total_amount NUMERIC(15,2) NOT NULL,
    paid_amount NUMERIC(15,2) NOT NULL DEFAULT 0,
    balance NUMERIC(15,2) NOT NULL,

    currency_code VARCHAR(10) NOT NULL DEFAULT 'PEN',

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    -- PENDING, PARTIAL, PAID, OVERDUE, WRITTEN_OFF

    notes TEXT,

    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,

    CONSTRAINT chk_ar_status
        CHECK (status IN ('PENDING', 'PARTIAL', 'PAID', 'OVERDUE', 'WRITTEN_OFF'))
);

CREATE INDEX idx_ar_customer ON account_receivable(customer_id, status) WHERE deleted_at IS NULL;
CREATE INDEX idx_ar_company ON account_receivable(company_id, due_date) WHERE deleted_at IS NULL;
CREATE INDEX idx_ar_ticket ON account_receivable(sale_ticket_id) WHERE deleted_at IS NULL;

-- Receivable Payments
CREATE TABLE IF NOT EXISTS receivable_payment (
    id UUID PRIMARY KEY,
    receivable_id UUID NOT NULL REFERENCES account_receivable(id),
    company_id UUID NOT NULL,

    payment_date DATE NOT NULL,
    amount NUMERIC(15,2) NOT NULL,

    payment_method VARCHAR(30) NOT NULL,
    -- CASH, TRANSFER, CHECK, CARD

    reference VARCHAR(100),
    notes TEXT,

    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID,

    CONSTRAINT chk_rp_payment_method
        CHECK (payment_method IN ('CASH', 'TRANSFER', 'CHECK', 'CARD'))
);

CREATE INDEX idx_rp_receivable ON receivable_payment(receivable_id);
CREATE INDEX idx_rp_company ON receivable_payment(company_id);
