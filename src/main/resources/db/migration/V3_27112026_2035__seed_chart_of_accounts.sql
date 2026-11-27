-- Seed Chart of Accounts dasar
INSERT INTO account (code, name, type, parent_code)
VALUES ('1101', 'Kas', 'ASSET', NULL),
       ('1102', 'Bank', 'ASSET', NULL),
       ('1201', 'Piutang Usaha', 'ASSET', NULL),
       ('1401', 'Perlengkapan', 'ASSET', NULL),
       ('1501', 'Peralatan', 'ASSET', NULL),
       ('2101', 'Utang Usaha', 'LIABILITY', NULL),
       ('2201', 'Utang Gaji', 'LIABILITY', NULL),
       ('3101', 'Modal Pemilik', 'EQUITY', NULL),
       ('3201', 'Laba Ditahan', 'EQUITY', NULL),
       ('4101', 'Pendapatan Jasa', 'REVENUE', NULL),
       ('4201', 'Pendapatan Lain-lain', 'REVENUE', NULL),
       ('5101', 'Beban Gaji', 'EXPENSE', NULL),
       ('5201', 'Beban Sewa', 'EXPENSE', NULL),
       ('5301', 'Beban Listrik', 'EXPENSE', NULL);
