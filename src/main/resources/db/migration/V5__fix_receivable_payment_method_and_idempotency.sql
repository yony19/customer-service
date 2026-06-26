-- =========================================================
-- V5: Fix receivable_payment payment_method CHECK + AR idempotency
-- (a) Accept YAPE / PLIN as receivable payment methods
-- (b) Prevent duplicate active account_receivable per sale ticket
-- =========================================================

-- (a) Widen payment_method CHECK to include YAPE and PLIN
ALTER TABLE receivable_payment DROP CONSTRAINT IF EXISTS chk_rp_payment_method;
ALTER TABLE receivable_payment ADD CONSTRAINT chk_rp_payment_method
    CHECK (payment_method IN ('CASH', 'TRANSFER', 'CHECK', 'CARD', 'YAPE', 'PLIN'));

-- (b) Prevent a second active receivable for the same sale ticket.
-- Partial unique index: ignores NULL sale_ticket_id and soft-deleted rows.
CREATE UNIQUE INDEX IF NOT EXISTS uq_ar_sale_ticket_active
    ON account_receivable (sale_ticket_id)
    WHERE sale_ticket_id IS NOT NULL AND deleted_at IS NULL;
