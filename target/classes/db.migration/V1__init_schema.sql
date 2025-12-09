-- V1__init_schema.sql
-- Initial schema for Conveyancer API (aligned with Spring Boot entities)

-- ============================================================
-- EXTENSIONS
-- ============================================================
-- Enable pgcrypto so we can use gen_random_uuid() where needed
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================
-- FIRMS (FirmEntity)
-- ============================================================
CREATE TABLE firms (
                       id              UUID PRIMARY KEY,
                       name            VARCHAR(255) NOT NULL,
                       practice_number VARCHAR(50),
                       address         TEXT,
                       phone           VARCHAR(50),
                       email           VARCHAR(255),
    -- JPA cares about: activeCases, riskScore, status
                       active_cases    INTEGER,
                       risk_score      INTEGER,
                       status          VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    -- Legacy fields kept for compatibility (ignored by JPA)
                       is_active       BOOLEAN NOT NULL DEFAULT TRUE,
                       max_open_cases  INTEGER,
                       created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
                       updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- BENEFICIARIES (BeneficiaryEntity)
-- ============================================================
CREATE TABLE beneficiaries (
                               id           UUID PRIMARY KEY,
                               first_name   VARCHAR(255) NOT NULL,
                               last_name    VARCHAR(255) NOT NULL,
                               id_number    VARCHAR(100) NOT NULL,
                               phone        VARCHAR(50),
                               email        VARCHAR(255),
                               address      TEXT,
                               stand_number VARCHAR(100),
                               erf_number   VARCHAR(100),
                               municipality VARCHAR(255),
                               latitude     NUMERIC(10,6),
                               longitude    NUMERIC(10,6),
                               created_at   TIMESTAMP NOT NULL DEFAULT NOW(),
                               updated_at   TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- USERS (UserEntity)
-- ============================================================
CREATE TABLE users (
                       id                       UUID PRIMARY KEY,
                       email                    VARCHAR(255) NOT NULL UNIQUE,
                       full_name                VARCHAR(255) NOT NULL,
                       password_hash            VARCHAR(255) NOT NULL,
                       role                     VARCHAR(50) NOT NULL,
                       firm_id                  UUID REFERENCES firms(id),
                       requires_password_change BOOLEAN NOT NULL DEFAULT TRUE,
                       active                   BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at               TIMESTAMP NOT NULL DEFAULT NOW(),
                       updated_at               TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users(email);

-- ============================================================
-- CASES  (CaseEntity)
-- ============================================================
CREATE TABLE cases (
                       id                   UUID PRIMARY KEY,
                       reference            VARCHAR(100) NOT NULL,
                       title                VARCHAR(255) NOT NULL,
                       status               VARCHAR(50) NOT NULL,
                       beneficiary_id       UUID NOT NULL REFERENCES beneficiaries(id),
                       firm_id              UUID REFERENCES firms(id),
                       primary_conveyancer_id UUID REFERENCES users(id),
                       created_by_user_id   UUID NOT NULL REFERENCES users(id),
                       target_transfer_date DATE,
                       property_description TEXT,
                       notes                TEXT,
                       created_at           TIMESTAMP NOT NULL DEFAULT NOW(),
                       updated_at           TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_cases_status       ON cases(status);
CREATE INDEX idx_cases_firm         ON cases(firm_id);
CREATE INDEX idx_cases_primary_conv ON cases(primary_conveyancer_id);

-- ============================================================
-- CASE ASSIGNMENTS  (CaseAssignmentEntity)
-- ============================================================
-- Entity fields:
--  id (UUID)
--  caseEntity (case_id, FK -> cases)
--  fromFirm (from_firm_id, nullable)
--  toFirm (to_firm_id, FK -> firms)
--  assignedUser (assigned_user_id, FK -> users)
--  reason
--  createdAt
CREATE TABLE case_assignments (
                                  id               UUID PRIMARY KEY,
                                  case_id          UUID NOT NULL REFERENCES cases(id),
                                  from_firm_id     UUID REFERENCES firms(id),
                                  to_firm_id       UUID NOT NULL REFERENCES firms(id),
                                  assigned_user_id UUID REFERENCES users(id),
                                  reason           TEXT,
                                  created_at       TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_case_assignments_case ON case_assignments(case_id);
CREATE INDEX idx_case_assignments_user ON case_assignments(assigned_user_id);

-- ============================================================
-- PAYMENTS  (PaymentEntity)
-- ============================================================
-- Entity fields:
--  id (UUID)
--  caseEntity (case_id, FK -> cases)
--  amount
--  status (PaymentStatus enum as VARCHAR)
--  createdAt
--  updatedAt
--
-- We KEEP certificate_number, firm_id, milestone, issue_date, paid_date, notes
-- for compatibility with existing seed data and UI copy.
CREATE TABLE payments (
                          id                  UUID PRIMARY KEY,
                          case_id             UUID REFERENCES cases(id),
                          certificate_number  VARCHAR(100),
                          firm_id             UUID REFERENCES firms(id),
                          amount              NUMERIC(12,2) NOT NULL,
                          milestone           VARCHAR(255),
                          status              VARCHAR(50) NOT NULL,
                          issue_date          DATE,
                          paid_date           DATE,
                          created_by_user_id  UUID REFERENCES users(id),
                          notes               TEXT,
                          created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
                          updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payments_firm ON payments(firm_id);
CREATE INDEX idx_payments_case ON payments(case_id);

-- ============================================================
-- FIELD VISITS  (FieldVisitEntity)
-- ============================================================
-- Entity fields:
--  id (UUID)
--  assignment (assignment_id, FK -> case_assignments)
--  lat, lng, accuracy (Double in JPA)
--  notes
--  photoUrl
--  createdAt
CREATE TABLE field_visits (
                              id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              assignment_id UUID NOT NULL REFERENCES case_assignments(id),
                              lat           DOUBLE PRECISION,
                              lng           DOUBLE PRECISION,
                              accuracy      DOUBLE PRECISION,
                              notes         TEXT,
                              photo_url     VARCHAR(1024),
                              created_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_field_visits_assignment ON field_visits(assignment_id);

-- ============================================================
-- CASE TRANSFERS  (optional, for future CaseTransfer entity)
-- ============================================================
CREATE TABLE case_transfers (
                                id                   UUID PRIMARY KEY,
                                case_id              UUID NOT NULL REFERENCES cases(id),
                                from_firm_id         UUID REFERENCES firms(id),
                                to_firm_id           UUID REFERENCES firms(id),
                                requested_by_user_id UUID NOT NULL REFERENCES users(id),
                                approved_by_user_id  UUID REFERENCES users(id),
                                status               VARCHAR(50) NOT NULL,
                                request_date         TIMESTAMP NOT NULL DEFAULT NOW(),
                                decision_date        TIMESTAMP,
                                notes                TEXT
);

CREATE INDEX idx_case_transfers_case      ON case_transfers(case_id);
CREATE INDEX idx_case_transfers_from_firm ON case_transfers(from_firm_id);
CREATE INDEX idx_case_transfers_to_firm   ON case_transfers(to_firm_id);
