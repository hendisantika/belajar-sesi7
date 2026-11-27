@posting
Feature: Posting jurnal ke buku besar
  Agar saldo akun di buku besar selalu benar

  Scenario: Jurnal seimbang berhasil diposting
    Given akun "1101" dan "4101" aktif
    And jurnal "JV-001" berstatus APPROVED dengan baris:
      | akun | debit  | kredit |
      | 1101 | 500000 | 0      |
      | 4101 | 0      | 500000 |
    When accountant memposting jurnal "JV-001"
    Then status jurnal "JV-001" menjadi POSTED
    And saldo akun "1101" adalah 500000

  Scenario: Posting ke periode terkunci ditolak
    Given periode bulan lalu sudah dikunci
    And jurnal "JV-002" bulan lalu berstatus APPROVED
    When accountant memposting jurnal "JV-002"
    Then posting ditolak dengan status 409
