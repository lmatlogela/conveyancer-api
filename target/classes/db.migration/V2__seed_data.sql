-- V2__seed_data.sql
-- Seed script with exact mock data from Flutter app
-- NOTE: The BCrypt hash used below is just an example.
-- Regenerate a proper hash for 'Password123!' in your environment
-- and replace all occurrences if needed.

-- ============================================================
-- FIRMS
-- ============================================================
INSERT INTO firms (
    id,
    name,
    practice_number,
    address,
    phone,
    email,
    is_active,
    max_open_cases,
    active_cases,
    risk_score
)
VALUES
    ('11111111-1111-1111-1111-111111111111',
     'Pearson Specter Litt',
     'PN001',
     NULL,
     '+27 11 123 4567',
     'contact@psl.co.za',
     TRUE,
     20,
     12,
     15),
    ('22222222-2222-2222-2222-222222222222',
     'Hamlin Hamlin McGill',
     'PN002',
     NULL,
     '+27 11 234 5678',
     'info@hhm.co.za',
     TRUE,
     15,
     8,
     8),
    ('33333333-3333-3333-3333-333333333333',
     'Wexler McGill',
     'PN003',
     NULL,
     '+27 11 345 6789',
     'hello@wm.co.za',
     TRUE,
     10,
     0,
     20);

-- ============================================================
-- BENEFICIARIES
-- (with stand/erf + geo)
-- ============================================================
INSERT INTO beneficiaries (
    id,
    first_name,
    last_name,
    id_number,
    phone,
    email,
    address,
    stand_number,
    erf_number,
    municipality,
    latitude,
    longitude
)
VALUES
    ('44444444-4444-4444-4444-444444444444',
     'Thabo',
     'Mbeki',
     '6506015800089',
     NULL,
     NULL,
     NULL,
     'STD-991',
     'ERF-991',
     'City of Johannesburg',
     -26.2041,
     28.0473),
    ('55555555-5555-5555-5555-555555555555',
     'Nelson',
     'Mandela',
     '1807185008087',
     NULL,
     NULL,
     NULL,
     'STD-221',
     'ERF-221',
     'City of Ekurhuleni',
     -26.1630,
     28.1760),
    ('66666666-6666-6666-6666-666666666666',
     'Desmond',
     'Tutu',
     '3110075009084',
     NULL,
     NULL,
     NULL,
     'STD-003',
     'ERF-003',
     'City of Cape Town',
     -33.9249,
     18.4241),
    ('77777777-7777-7777-7777-777777777777',
     'Miriam',
     'Makeba',
     '3203045009087',
     NULL,
     NULL,
     NULL,
     'STD-112',
     'ERF-112',
     'City of Johannesburg',
     -26.1850,
     28.0294);

-- ============================================================
-- USERS
-- (all using the same BCrypt hash example)
-- ============================================================
INSERT INTO users (
    id,
    email,
    full_name,
    password_hash,
    role,
    firm_id,
    requires_password_change,
    active
)
VALUES
    -- Sarah, Conveyancer at PSL
    ('d52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11',
     'sarah@psl.law',
     'Sarah Peterson',
     '$2b$10$EthiRZsKY6pkJEgGJe5dveZ2mpKSnSgNT6NselgYkpdx6c5HfDj5a',
     'CONVEYANCER',
     '11111111-1111-1111-1111-111111111111',
     FALSE,
     TRUE),

    -- Mike, Case Manager
    ('a9c2f7e8-1b23-4c45-9e10-2f3a4b5c6d70',
     'mike@cms.gov',
     'Mike Daniels',
     '$2b$10$EthiRZsKY6pkJEgGJe5dveZ2mpKSnSgNT6NselgYkpdx6c5HfDj5a',
     'CASE_MANAGER',
     NULL,
     FALSE,
     TRUE),

    -- Louis, Finance
    ('7e3b2c1d-4f56-4789-9abc-1234de567890',
     'louis@treasury.gov',
     'Louis Martin',
     '$2b$10$EthiRZsKY6pkJEgGJe5dveZ2mpKSnSgNT6NselgYkpdx6c5HfDj5a',
     'FINANCE',
     NULL,
     FALSE,
     TRUE),

    -- System Admin
    ('3f2e1d0c-9b8a-4c7d-8e6f-5a4b3c2d1e0f',
     'admin@cms.gov',
     'System Admin',
     '$2b$10$EthiRZsKY6pkJEgGJe5dveZ2mpKSnSgNT6NselgYkpdx6c5HfDj5a',
     'ADMIN',
     NULL,
     FALSE,
     TRUE);

-- ============================================================
-- CASES
-- ============================================================
INSERT INTO cases (
    id,
    reference,
    title,
    status,
    beneficiary_id,
    firm_id,
    primary_conveyancer_id,
    created_by_user_id,
    target_transfer_date,
    property_description,
    notes,
    created_at
)
VALUES
    ('88888888-8888-8888-8888-888888888888',
     'CASE-2024-0001',
     'Transfer for Thabo Mbeki',
     'ASSIGNED',
     '44444444-4444-4444-4444-444444444444',
     '11111111-1111-1111-1111-111111111111',
     'd52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11',
     'a9c2f7e8-1b23-4c45-9e10-2f3a4b5c6d70',
     NULL,
     'Property: Stand STD-991, Erf ERF-991, City of Johannesburg',
     'Initial case for Thabo Mbeki',
     '2024-11-01 00:00:00'::timestamp),

    ('99999999-9999-9999-9999-999999999999',
     'CASE-2024-0002',
     'Transfer for Nelson Mandela',
     'LODGED',
     '55555555-5555-5555-5555-555555555555',
     '11111111-1111-1111-1111-111111111111',
     'd52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11',
     'a9c2f7e8-1b23-4c45-9e10-2f3a4b5c6d70',
     NULL,
     'Property: Stand STD-221, Erf ERF-221, City of Ekurhuleni',
     'Initial case for Nelson Mandela',
     '2024-10-15 00:00:00'::timestamp),

    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
     'CASE-2024-0003',
     'Transfer for Desmond Tutu',
     'PENDING_ASSIGNMENT',
     '66666666-6666-6666-6666-666666666666',
     NULL,
     NULL,
     'a9c2f7e8-1b23-4c45-9e10-2f3a4b5c6d70',
     NULL,
     'Property: Stand STD-003, Erf ERF-003, City of Cape Town',
     'Initial case for Desmond Tutu',
     '2024-12-01 00:00:00'::timestamp),

    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
     'CASE-2024-0004',
     'Transfer for Miriam Makeba',
     'REGISTERED',
     '77777777-7777-7777-7777-777777777777',
     '22222222-2222-2222-2222-222222222222',
     'd52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11',
     'a9c2f7e8-1b23-4c45-9e10-2f3a4b5c6d70',
     NULL,
     'Property: Stand STD-112, Erf ERF-112, City of Johannesburg',
     'Initial case for Miriam Makeba',
     '2024-09-20 00:00:00'::timestamp);

-- ============================================================
-- CASE ASSIGNMENTS (aligned to CaseAssignmentEntity)
-- ============================================================
INSERT INTO case_assignments (
    id,
    case_id,
    from_firm_id,
    to_firm_id,
    assigned_user_id,
    reason,
    created_at
)
VALUES
    ('cccccccc-cccc-cccc-cccc-cccccccccccc',
     '88888888-8888-8888-8888-888888888888',
     NULL,
     '11111111-1111-1111-1111-111111111111',
     'd52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11',
     'Initial assignment – IN_PROGRESS, SLA 2024-12-15',
     '2024-11-01 00:00:00'::timestamp),

    ('dddddddd-dddd-dddd-dddd-dddddddddddd',
     '99999999-9999-9999-9999-999999999999',
     NULL,
     '11111111-1111-1111-1111-111111111111',
     'd52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11',
     'Initial assignment – IN_PROGRESS, SLA 2024-12-20',
     '2024-10-15 00:00:00'::timestamp),

    ('eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
     'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
     NULL,
     '22222222-2222-2222-2222-222222222222',
     'd52a1b4c-8a2f-4f93-bc5c-9f1e7b2e9a11',
     'Initial assignment – COMPLETED, SLA 2024-11-25',
     '2024-09-20 00:00:00'::timestamp);

-- ============================================================
-- PAYMENTS (aligned to PaymentEntity + extra fields)
-- ============================================================
INSERT INTO payments (
    id,
    certificate_number,
    firm_id,
    amount,
    milestone,
    status,
    case_id,
    issue_date,
    paid_date,
    created_by_user_id,
    notes,
    created_at
)
VALUES
    -- For Thabo's case (CASE-2024-0001)
    ('ffffffff-ffff-ffff-ffff-ffffffffffff',
     'PC-2024-001',
     '11111111-1111-1111-1111-111111111111',
     15000.00,
     'Transfer Registration',
     'PENDING',
     '88888888-8888-8888-8888-888888888888',
     '2024-11-20',
     NULL,
     '7e3b2c1d-4f56-4789-9abc-1234de567890',
     'Provisional payment certificate for Thabo Mbeki transfer',
     '2024-11-20 00:00:00'::timestamp),

    -- For Miriam''s case (CASE-2024-0004)
    ('123e4567-e89b-12d3-a456-426614174000',
     'PC-2024-002',
     '22222222-2222-2222-2222-222222222222',
     12000.00,
     'Deed Lodgement',
     'APPROVED',
     'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
     '2024-11-10',
     NULL,
     '7e3b2c1d-4f56-4789-9abc-1234de567890',
     'Approved payment certificate for Miriam Makeba transfer',
     '2024-11-15 00:00:00'::timestamp),

    -- For Nelson''s case (CASE-2024-0002)
    ('223e4567-e89b-12d3-a456-426614174001',
     'PC-2024-003',
     '11111111-1111-1111-1111-111111111111',
     18000.00,
     'Bond Registration',
     'PAID',
     '99999999-9999-9999-9999-999999999999',
     '2024-10-25',
     '2024-10-30',
     '7e3b2c1d-4f56-4789-9abc-1234de567890',
     'Paid certificate for Nelson Mandela bond registration',
     '2024-10-30 00:00:00'::timestamp);

-- ============================================================
-- FIELD VISITS
-- (no mock data yet, but structure is ready for Flutter app)
-- ============================================================
-- INSERT INTO field_visits (...) VALUES (...);
