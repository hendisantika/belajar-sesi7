@validasi
Feature: Validasi pembuatan jurnal

  Scenario Outline: Jurnal dengan debit <debit> dan kredit <kredit>
    Given akun "1101" dan "4101" aktif
    When accountant membuat jurnal dengan debit <debit> dan kredit <kredit>
    Then respons API berstatus <status>

    Examples: Jurnal valid
      | debit  | kredit | status |
      | 100000 | 100000 | 201    |
      | 100.50 | 100.5  | 201    |

    Examples: Jurnal ditolak
      | debit  | kredit | status |
      | 100000 | 90000  | 400    |
      | 0      | 0      | 400    |
      | -5000  | -5000  | 400    |
