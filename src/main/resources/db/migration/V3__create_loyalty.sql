-- =========================================================
-- LOYALTY PROGRAM
-- Points accumulation, tiers, and redemption
-- =========================================================

CREATE TABLE IF NOT EXISTS loyalty_program (
    id UUID PRIMARY KEY,
    company_id UUID NOT NULL,
    name VARCHAR(100) NOT NULL,
    points_per_currency NUMERIC(10,2) NOT NULL DEFAULT 1,
    redemption_rate NUMERIC(10,4) NOT NULL DEFAULT 0.01,
    min_points_redeem INT NOT NULL DEFAULT 100,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID
);
CREATE INDEX idx_lp_company ON loyalty_program(company_id);

CREATE TABLE IF NOT EXISTS loyalty_tier (
    id UUID PRIMARY KEY,
    program_id UUID NOT NULL REFERENCES loyalty_program(id),
    name VARCHAR(50) NOT NULL,
    min_points INT NOT NULL DEFAULT 0,
    earn_multiplier NUMERIC(5,2) NOT NULL DEFAULT 1.0,
    discount_percent NUMERIC(5,2) DEFAULT 0,
    sort_order INT NOT NULL DEFAULT 0
);
CREATE INDEX idx_lt_program ON loyalty_tier(program_id);

CREATE TABLE IF NOT EXISTS loyalty_account (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    program_id UUID NOT NULL REFERENCES loyalty_program(id),
    current_points INT NOT NULL DEFAULT 0,
    lifetime_points INT NOT NULL DEFAULT 0,
    current_tier_id UUID REFERENCES loyalty_tier(id),
    enrolled_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE(customer_id, program_id)
);
CREATE INDEX idx_la_customer ON loyalty_account(customer_id);

CREATE TABLE IF NOT EXISTS loyalty_transaction (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL REFERENCES loyalty_account(id),
    type VARCHAR(20) NOT NULL,
    points INT NOT NULL,
    balance_after INT NOT NULL,
    reference_id UUID,
    reference_type VARCHAR(30),
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID
);
CREATE INDEX idx_ltx_account ON loyalty_transaction(account_id, created_at);
