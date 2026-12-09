-- ============================================================
-- SCHEMO - initial verified scheme data
-- Sources: official government portals only.
-- Rows with verified = 0 still need administrator verification.
-- ============================================================
USE schemo_db;

-- ------------------------------------------------------------
-- PM-KISAN
-- Source: https://pmkisan.gov.in (Department of Agriculture & Farmers Welfare)
-- ------------------------------------------------------------
INSERT INTO schemes (code, name, description, department, category, scheme_type,
                     benefits, required_documents, application_procedure, official_url,
                     info_source, last_verified_date, verified, active, created_at, updated_at)
VALUES ('PM-KISAN', 'Pradhan Mantri Kisan Samman Nidhi',
        'Central sector scheme providing income support to landholding farmer families across India.',
        'Ministry of Agriculture and Farmers Welfare', 'AGRICULTURE', 'CENTRAL',
        'Rs. 6,000 per year paid in three equal instalments directly to the bank account of the farmer family.',
        'Aadhaar card; bank account details; landholding/land records (as per State norms).',
        'Register as a new farmer on the PM-KISAN portal, complete eKYC, and the instalment is credited via DBT after State/UT verification.',
        'https://pmkisan.gov.in/', 'Official PM-KISAN portal - pmkisan.gov.in',
        '2026-12-06', 1, 1, NOW(6), NOW(6));

INSERT INTO eligibility_rules (scheme_id, param, operator, value, description)
SELECT id, 'OCCUPATION', 'IN', 'Farmer',
       'The scheme is open to landholding farmer families (excludes institutional landholders and higher income-tax payer categories).'
FROM schemes WHERE code = 'PM-KISAN';

-- ------------------------------------------------------------
-- Ayushman Bharat PM-JAY
-- Source: https://pmjay.gov.in (National Health Authority)
-- Numeric income threshold not published uniformly; flagged unverified.
-- ------------------------------------------------------------
INSERT INTO schemes (code, name, description, department, category, scheme_type,
                     benefits, required_documents, application_procedure, official_url,
                     info_source, last_verified_date, verified, active, created_at, updated_at)
VALUES ('PM-JAY', 'Ayushman Bharat Pradhan Mantri Jan Arogya Yojana',
        'Health assurance scheme providing cashless secondary and tertiary hospitalisation cover to eligible families.',
        'National Health Authority, Ministry of Health and Family Welfare', 'HEALTHCARE', 'CENTRAL',
        'Up to Rs. 5 lakh per family per year for cashless treatment at empanelled public and private hospitals.',
        'Aadhaar or any government ID; PM-JAY golden card issued after eligibility confirmation at an empanelled hospital or CSC.',
        'Check family eligibility on the official portal (am I eligible), then visit the nearest Ayushman Mitra desk / CSC with ID to get the e-card.',
        'https://pmjay.gov.in/', 'Official PM-JAY portal - pmjay.gov.in',
        '2026-12-06', 0, 1, NOW(6), NOW(6));

INSERT INTO eligibility_rules (scheme_id, param, operator, value, description)
SELECT id, 'INCOME_MAX', 'LTE', '100000',
       'Targeted at low-income / deprived families as per SECC criteria. Threshold pending administrator verification.'
FROM schemes WHERE code = 'PM-JAY';

-- ------------------------------------------------------------
-- NSP - Central Sector Scheme of Scholarship for College and University Students
-- Source: https://scholarships.gov.in
-- ------------------------------------------------------------
INSERT INTO schemes (code, name, description, department, category, scheme_type,
                     benefits, required_documents, application_procedure, official_url,
                     info_source, last_verified_date, verified, active, created_at, updated_at)
VALUES ('NSP-CSSS', 'Central Sector Scheme of Scholarship for College and University Students (NSP)',
        'Merit-cum-means scholarship for students who have passed Class 12 and are pursuing regular college/university courses.',
        'Ministry of Education (via National Scholarship Portal)', 'EDUCATION', 'CENTRAL',
        'Rs. 12,000 per annum for the first three years of college/university courses and Rs. 20,000 per annum in the 4th and 5th years.',
        'Class 12 marksheet; income certificate; bank account (DBT enabled); Aadhaar; bonafide certificate from institution.',
        'Register on the National Scholarship Portal, fill the scholarship form for the academic year, and submit with institution verification.',
        'https://scholarships.gov.in/', 'National Scholarship Portal - scholarships.gov.in',
        '2026-12-06', 1, 1, NOW(6), NOW(6));

INSERT INTO eligibility_rules (scheme_id, param, operator, value, description)
SELECT id, 'EDUCATION', 'IN', 'Class 12|Diploma|Graduate|Post Graduate',
       'Open to students pursuing regular degree/college courses after passing Class 12 (usually with minimum 80% in Class 12 board exams).'
FROM schemes WHERE code = 'NSP-CSSS';

INSERT INTO eligibility_rules (scheme_id, param, operator, value, description)
SELECT id, 'INCOME_MAX', 'LTE', '800000',
       'Family income from all sources must not exceed Rs. 8 lakh per annum.'
FROM schemes WHERE code = 'NSP-CSSS';

INSERT INTO eligibility_rules (scheme_id, param, operator, value, description)
SELECT id, 'AGE_MIN', 'GTE', '17',
       'Applicants are typically 17 or older, having passed Class 12.'
FROM schemes WHERE code = 'NSP-CSSS';

-- ------------------------------------------------------------
-- Pradhan Mantri Awas Yojana - Urban 2.0
-- Source: https://pmay-urban.gov.in / https://pmaymis.gov.in
-- Income band simplified; flagged unverified for exact thresholds.
-- ------------------------------------------------------------
INSERT INTO schemes (code, name, description, department, category, scheme_type,
                     benefits, required_documents, application_procedure, official_url,
                     info_source, last_verified_date, verified, active, created_at, updated_at)
VALUES ('PMAY-U', 'Pradhan Mantri Awas Yojana - Urban 2.0',
        'Housing assistance for urban poor and middle-income families to construct, purchase or rent a house.',
        'Ministry of Housing and Urban Affairs', 'HOUSING', 'CENTRAL',
        'Central assistance towards construction/purchase of a pucca house under EWS, LIG, MIG and ARHC components of PMAY-U 2.0.',
        'Aadhaar; income proof; residence proof; bank account; existing property declaration (as applicable).',
        'Apply through the PMAY MIS portal or the state urban development department; beneficiary lists are then verified by ULB.',
        'https://pmay-urban.gov.in/', 'PMAY-U official portals - pmay-urban.gov.in, pmaymis.gov.in',
        '2026-12-06', 0, 1, NOW(6), NOW(6));

INSERT INTO eligibility_rules (scheme_id, param, operator, value, description)
SELECT id, 'INCOME_MAX', 'LTE', '900000',
       'Targets EWS/LIG/MIG urban households; component-wise income bands must be confirmed by administrator review.'
FROM schemes WHERE code = 'PMAY-U';

-- ------------------------------------------------------------
-- PM Mudra Yojana (PMMY)
-- Source: https://www.mudra.org.in (loans via banks, NBFCs, MFIs)
-- ------------------------------------------------------------
INSERT INTO schemes (code, name, description, department, category, scheme_type,
                     benefits, required_documents, application_procedure, official_url,
                     info_source, last_verified_date, verified, active, created_at, updated_at)
VALUES ('PMMY', 'Pradhan Mantri Mudra Yojana',
        'Collateral-free micro-credit for small/micro enterprises in Shishu, Kishore and Tarun categories.',
        'Ministry of Finance (MUDRA, a subsidiary of SIDBI)', 'EMPLOYMENT', 'CENTRAL',
        'Loans up to Rs. 10 lakh (Shishu up to 50k, Kishore 50k-5 lakh, Tarun 5-10 lakh) without collateral for non-farm income-generating activity.',
        'Identity and address proof (Aadhaar/PAN); business plan; quotation of machinery/goods to be purchased; bank account details.',
        'Apply at any bank, NBFC or MFI branch, or online via the Udyamimitra portal; loan is sanctioned as per lender norms.',
        'https://www.mudra.org.in/', 'MUDRA official site - mudra.org.in',
        '2026-12-06', 1, 1, NOW(6), NOW(6));

INSERT INTO eligibility_rules (scheme_id, param, operator, value, description)
SELECT id, 'AGE_MIN', 'GTE', '18',
       'Applicant must be at least 18 years old to avail a business loan.'
FROM schemes WHERE code = 'PMMY';

-- ------------------------------------------------------------
-- Sukanya Samriddhi Yojana
-- Source: https://www.indiapost.gov.in / PIB
-- ------------------------------------------------------------
INSERT INTO schemes (code, name, description, department, category, scheme_type,
                     benefits, required_documents, application_procedure, official_url,
                     info_source, last_verified_date, verified, active, created_at, updated_at)
VALUES ('SSY', 'Sukanya Samriddhi Yojana',
        'Small savings scheme for the girl child, part of the Beti Bachao Beti Padhao initiative.',
        'Ministry of Finance (Department of Financial Services)', 'WOMEN_WELFARE', 'CENTRAL',
        'High-interest deposit account for the girl child (rate notified quarterly, currently 8.2% p.a.); partial withdrawal allowed for education and marriage.',
        'Girl child birth certificate; parents ID and address proof; photographs.',
        'Open the account at any post office or authorised bank branch in the name of the girl child.',
        'https://www.indiapost.gov.in/banking-services/savings', 'India Post savings schemes / PIB releases',
        '2026-12-06', 1, 1, NOW(6), NOW(6));

INSERT INTO eligibility_rules (scheme_id, param, operator, value, description)
SELECT id, 'GENDER', 'EQ', 'FEMALE',
       'The account can be opened only in the name of a girl child.'
FROM schemes WHERE code = 'SSY';

INSERT INTO eligibility_rules (scheme_id, param, operator, value, description)
SELECT id, 'AGE_MAX', 'LTE', '10',
       'Account can be opened for a girl below 10 years of age.'
FROM schemes WHERE code = 'SSY';

-- ------------------------------------------------------------
-- Default ADMIN account (email: admin@schemo.local, password: admin123)
-- BCrypt hash generated with the same encoder as the application.
-- CHANGE THIS PASSWORD IMMEDIATELY after first login in any real deployment.
-- ------------------------------------------------------------
INSERT INTO users (email, password_hash, role, created_at, updated_at)
VALUES ('admin@schemo.local',
        '$2a$10$CH08ZOdMLW4CFSJSd1CLpuN5K9Ux4ouLENd7w2gvdtSGBE7Q9f5AW',
        'ADMIN', NOW(6), NOW(6));
