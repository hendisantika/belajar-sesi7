@api-pw
Feature: Pengujian API akuntansi dengan Playwright

  Background:
    Given API akuntansi siap diakses
    And akun "1101" dan "4101" aktif

  # TC-01 | API Sesi 4: POST /api/v1/journals
  Scenario: Jurnal tidak seimbang ditolak dan tidak tersimpan
    When accountant mengirim jurnal "JV-901" dengan debit 500000 dan kredit 450000
    Then respons berstatus 400 dengan pesan "seimbang"
    And jurnal "JV-901" tidak ada di database

  # TC-02 | API Sesi 5: POST /journals/{id}/post + GET /ledger/{code}
  Scenario: Posting ulang dengan Idempotency-Key sama tidak menggandakan saldo
    Given jurnal "JV-902" sebesar 750000 berstatus APPROVED
    When accountant memposting jurnal "JV-902" dua kali dengan key "post-JV-902"
    Then kedua respons berstatus 200
    And general ledger akun "1101" berisi 1 baris dengan saldo 750000
