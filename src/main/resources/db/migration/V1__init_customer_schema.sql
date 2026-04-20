-- =========================================================
-- DOCUMENT TYPE
-- Tipos de documento de identidad / fiscal
-- Extensible para múltiples países
-- =========================================================

CREATE TABLE document_type (
    code VARCHAR(20) PRIMARY KEY,

    name VARCHAR(100) NOT NULL,

    country_code VARCHAR(10),
    -- PE, CL, MX, US, BR, etc

    entity_type VARCHAR(20) NOT NULL,
    -- PERSON / BUSINESS / BOTH

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP,

    CONSTRAINT chk_document_type_entity_type
        CHECK (entity_type IN ('PERSON', 'BUSINESS', 'BOTH'))
);

CREATE INDEX idx_document_type_country
    ON document_type(country_code)
    WHERE is_active = TRUE;


INSERT INTO document_type (code, name, country_code, entity_type) VALUES
-- Perú
('DNI', 'Documento Nacional de Identidad', 'PE', 'PERSON'),
('RUC', 'Registro Único de Contribuyentes', 'PE', 'BUSINESS'),
('CE', 'Carné de Extranjería', 'PE', 'PERSON'),
-- Internacional
('PASSPORT', 'Passport', NULL, 'PERSON'),
('TAX_ID', 'Generic Tax ID', NULL, 'BUSINESS'),
-- Chile
('RUT', 'Rol Único Tributario', 'CL', 'BOTH'),
-- México
('RFC', 'Registro Federal de Contribuyentes', 'MX', 'BOTH'),
('CURP', 'Clave Única de Registro de Población', 'MX', 'PERSON'),
-- Brasil
('CPF', 'Cadastro de Pessoas Físicas', 'BR', 'PERSON'),
('CNPJ', 'Cadastro Nacional da Pessoa Jurídica', 'BR', 'BUSINESS'),
-- Estados Unidos
('SSN', 'Social Security Number', 'US', 'PERSON'),
('EIN', 'Employer Identification Number', 'US', 'BUSINESS'),
-- Colombia
('CC', 'Cédula de Ciudadanía', 'CO', 'PERSON'),
('NIT', 'Número de Identificación Tributaria', 'CO', 'BUSINESS');


CREATE TABLE customer (
    id UUID PRIMARY KEY,
    company_id UUID NOT NULL,

    customer_code VARCHAR(40),

    customer_type VARCHAR(20) NOT NULL DEFAULT 'PERSON',
    -- PERSON / BUSINESS / GENERIC

    document_type VARCHAR(20),
    document_number VARCHAR(30),

    legal_name VARCHAR(200) NOT NULL,
    trade_name VARCHAR(200),

    email VARCHAR(150),
    phone VARCHAR(50),
    mobile VARCHAR(50),

    country_code VARCHAR(10),

    state VARCHAR(100),
    city VARCHAR(100),
    district VARCHAR(100),

    address_line1 VARCHAR(250),
    address_line2 VARCHAR(250),
    postal_code VARCHAR(20),

    tax_responsibility VARCHAR(50),

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    -- ACTIVE / INACTIVE / BLOCKED

    is_generic BOOLEAN NOT NULL DEFAULT FALSE,
    is_taxpayer BOOLEAN NOT NULL DEFAULT FALSE,

    notes TEXT,

    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,

    created_by UUID,
    updated_by UUID,
    deleted_by UUID,

    CONSTRAINT fk_customer_document_type
        FOREIGN KEY (document_type)
        REFERENCES document_type(code),

    CONSTRAINT chk_customer_type
        CHECK (customer_type IN ('PERSON', 'BUSINESS', 'GENERIC')),

    CONSTRAINT chk_customer_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'BLOCKED')),

    CONSTRAINT chk_customer_legal_name_not_blank
        CHECK (length(trim(legal_name)) > 0),

    CONSTRAINT chk_customer_generic_consistency
        CHECK (
            (is_generic = TRUE AND customer_type = 'GENERIC')
            OR (is_generic = FALSE)
        )
);
-- búsqueda por documento
CREATE INDEX idx_customer_company_document
    ON customer(company_id, document_type, document_number)
    WHERE deleted_at IS NULL;

-- búsqueda por nombre
CREATE INDEX idx_customer_company_name
    ON customer(company_id, legal_name)
    WHERE deleted_at IS NULL;

-- búsqueda por nombre comercial
CREATE INDEX idx_customer_company_trade_name
    ON customer(company_id, trade_name)
    WHERE deleted_at IS NULL;

-- búsqueda por código cliente
CREATE INDEX idx_customer_company_customer_code
    ON customer(company_id, customer_code)
    WHERE deleted_at IS NULL;

-- estado
CREATE INDEX idx_customer_company_status
    ON customer(company_id, status)
    WHERE deleted_at IS NULL;

-- documento único por compañía
CREATE UNIQUE INDEX ux_customer_company_document
    ON customer(company_id, document_type, document_number)
    WHERE deleted_at IS NULL
      AND document_type IS NOT NULL
      AND document_number IS NOT NULL;

-- solo un cliente genérico por compañía
CREATE UNIQUE INDEX ux_customer_company_generic
    ON customer(company_id)
    WHERE is_generic = TRUE
      AND deleted_at IS NULL;



CREATE TABLE customer_address (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    company_id UUID NOT NULL,

    address_type VARCHAR(20) NOT NULL DEFAULT 'MAIN',
    -- MAIN / FISCAL / SHIPPING / BILLING / OTHER

    country_code VARCHAR(10),
    state VARCHAR(100),
    city VARCHAR(100),
    district VARCHAR(100),
    address_line1 VARCHAR(250) NOT NULL,
    address_line2 VARCHAR(250),
    postal_code VARCHAR(20),
    reference TEXT,

    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,

    CONSTRAINT fk_customer_address_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id),

    CONSTRAINT chk_customer_address_type
        CHECK (address_type IN ('MAIN', 'FISCAL', 'SHIPPING', 'BILLING', 'OTHER')),

    CONSTRAINT chk_customer_address_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_customer_address_customer
    ON customer_address(customer_id)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_customer_address_company
    ON customer_address(company_id)
    WHERE deleted_at IS NULL;


CREATE TABLE customer_contact (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    company_id UUID NOT NULL,

    contact_name VARCHAR(150) NOT NULL,
    role_name VARCHAR(100),

    email VARCHAR(150),
    phone VARCHAR(50),
    mobile VARCHAR(50),

    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,

    CONSTRAINT fk_customer_contact_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id),

    CONSTRAINT chk_customer_contact_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_customer_contact_customer
    ON customer_contact(customer_id)
    WHERE deleted_at IS NULL;


CREATE TABLE customer_note (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    company_id UUID NOT NULL,

    note_type VARCHAR(20) NOT NULL DEFAULT 'GENERAL',
    -- GENERAL / WARNING / INTERNAL / SALES

    note TEXT NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT now(),
    created_by UUID,
    updated_at TIMESTAMP,
    updated_by UUID,
    deleted_at TIMESTAMP,
    deleted_by UUID,

    CONSTRAINT fk_customer_note_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id),

    CONSTRAINT chk_customer_note_type
        CHECK (note_type IN ('GENERAL', 'WARNING', 'INTERNAL', 'SALES'))
);

CREATE INDEX idx_customer_note_customer
    ON customer_note(customer_id)
    WHERE deleted_at IS NULL;


CREATE TABLE customer_tag (
    id UUID PRIMARY KEY,
    company_id UUID NOT NULL,

    code VARCHAR(40) NOT NULL,
    name VARCHAR(100) NOT NULL,
    color VARCHAR(20),

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,

    CONSTRAINT chk_customer_tag_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE UNIQUE INDEX ux_customer_tag_company_code
    ON customer_tag(company_id, code)
    WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX ux_customer_tag_company_name
    ON customer_tag(company_id, name)
    WHERE deleted_at IS NULL;




CREATE TABLE customer_tag_assignment (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    tag_id UUID NOT NULL,
    company_id UUID NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT now(),
    created_by UUID,

    CONSTRAINT fk_customer_tag_assignment_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id),

    CONSTRAINT fk_customer_tag_assignment_tag
        FOREIGN KEY (tag_id) REFERENCES customer_tag(id)
);

CREATE UNIQUE INDEX ux_customer_tag_assignment_unique
    ON customer_tag_assignment(customer_id, tag_id);



CREATE TABLE customer_sales_summary (
    customer_id UUID PRIMARY KEY,
    company_id UUID NOT NULL,

    total_sales_count BIGINT NOT NULL DEFAULT 0,
    total_sales_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    total_refund_amount NUMERIC(14,2) NOT NULL DEFAULT 0,

    average_ticket_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    last_sale_at TIMESTAMP,
    last_payment_at TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT now(),

    CONSTRAINT fk_customer_sales_summary_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id)
);

CREATE INDEX idx_customer_sales_summary_company
    ON customer_sales_summary(company_id);


CREATE TABLE customer_purchase_history (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    company_id UUID NOT NULL,

    source_service VARCHAR(50) NOT NULL DEFAULT 'sales-service',
    ticket_id UUID NOT NULL,

    sale_document_type VARCHAR(20),
    sale_code VARCHAR(40),
    sale_datetime TIMESTAMP NOT NULL,

    currency_code VARCHAR(10) DEFAULT 'PEN',
    total_amount NUMERIC(14,2) NOT NULL,
    refund_amount NUMERIC(14,2) NOT NULL DEFAULT 0,

    status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    -- COMPLETED / REFUNDED / CANCELLED

    created_at TIMESTAMP NOT NULL DEFAULT now(),

    CONSTRAINT fk_customer_purchase_history_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id)
);

CREATE INDEX idx_customer_purchase_history_customer
    ON customer_purchase_history(customer_id, sale_datetime DESC);

CREATE INDEX idx_customer_purchase_history_company
    ON customer_purchase_history(company_id, sale_datetime DESC);


CREATE TABLE customer_credit_limit (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    company_id UUID NOT NULL,

    currency_code VARCHAR(10) NOT NULL DEFAULT 'PEN',
    credit_limit_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    available_credit_amount NUMERIC(14,2) NOT NULL DEFAULT 0,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    effective_from TIMESTAMP,
    effective_to TIMESTAMP,

    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP,
    created_by UUID,
    updated_by UUID,

    CONSTRAINT fk_customer_credit_limit_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id),

    CONSTRAINT chk_customer_credit_limit_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'EXPIRED'))
);

CREATE INDEX idx_customer_credit_limit_customer
    ON customer_credit_limit(customer_id, status);


CREATE TABLE customer_account_balance (
    customer_id UUID PRIMARY KEY,
    company_id UUID NOT NULL,

    currency_code VARCHAR(10) NOT NULL DEFAULT 'PEN',

    debit_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    credit_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    balance_amount NUMERIC(14,2) NOT NULL DEFAULT 0,

    updated_at TIMESTAMP NOT NULL DEFAULT now(),

    CONSTRAINT fk_customer_account_balance_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id)
);

CREATE INDEX idx_customer_account_balance_company
    ON customer_account_balance(company_id);


CREATE TABLE customer_statement (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    company_id UUID NOT NULL,

    movement_type VARCHAR(20) NOT NULL,
    -- INVOICE / PAYMENT / CREDIT_NOTE / DEBIT_NOTE / ADJUSTMENT

    source_service VARCHAR(50),
    source_id UUID,

    document_code VARCHAR(40),
    movement_date TIMESTAMP NOT NULL,

    debit_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    credit_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    balance_after NUMERIC(14,2) NOT NULL DEFAULT 0,

    currency_code VARCHAR(10) NOT NULL DEFAULT 'PEN',
    note TEXT,

    created_at TIMESTAMP NOT NULL DEFAULT now(),
    created_by UUID,

    CONSTRAINT fk_customer_statement_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id),

    CONSTRAINT chk_customer_statement_movement_type
        CHECK (movement_type IN ('INVOICE', 'PAYMENT', 'CREDIT_NOTE', 'DEBIT_NOTE', 'ADJUSTMENT'))
);

CREATE INDEX idx_customer_statement_customer_date
    ON customer_statement(customer_id, movement_date DESC);



