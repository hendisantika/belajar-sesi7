# belajar-sesi7

Implementasi **Sesi 07 – Automated Testing with JUnit, Mockito & Testcontainers**: API akuntansi sederhana
(Spring Boot 4, PostgreSQL, Flyway) beserta regression test suite-nya.

## Stack

- Java 25, Spring Boot 4.2 (Web MVC, Data JPA, Validation, Actuator)
- PostgreSQL 16 + Flyway (`ddl-auto=validate`)
- JUnit 5, Mockito, AssertJ, MockMvc
- Testcontainers (PostgreSQL asli di Docker) + REST Assured
- Cucumber (BDD) + Playwright for Java (`APIRequestContext`)

## API

| Sesi | Endpoint                                                       | Keterangan                                       |
|------|----------------------------------------------------------------|--------------------------------------------------|
| 3    | `POST/GET /api/v1/accounts`, `GET /api/v1/accounts/{id}`        | Chart of Accounts, pagination `?page&size&sort` |
| 3    | `PATCH /api/v1/accounts/{id}/deactivate`                        | Nonaktifkan akun (204)                           |
| 4    | `POST /api/v1/journals`, `POST /api/v1/journals/{id}/approve`   | Jurnal harus seimbang, kalau tidak 400 + rollback |
| 5    | `POST /api/v1/journals/{id}/post` (header `Idempotency-Key`)    | Posting idempotent ke general ledger             |
| 5    | `GET /api/v1/ledger/{code}?from&to`                             | General ledger per akun                          |
| 6    | `GET /api/v1/reports/trial-balance?asOf`                        | Neraca saldo                                     |
| 6    | `POST /api/v1/periods/{yyyy-MM}/lock`                           | Kunci periode; posting ke periode terkunci 409  |

Halaman web Chart of Accounts tersedia di `http://localhost:8080/accounts` (HTML + vanilla JS yang memanggil API di atas).

Error memakai `ProblemDetail` (`detail`, dan `errors` untuk validasi).

## Migrasi Flyway

Lokasi `src/main/resources/db/migration`, format nama `Vx_DDMMYYYY_HHMM__description.sql`:

```
V1_27112026_2033__create_table_account.sql
V2_27112026_2034__create_table_journal_ledger_period.sql
V3_27112026_2035__seed_chart_of_accounts.sql
```

## Menjalankan

```bash
./mvnw spring-boot:run        # PostgreSQL otomatis dinyalakan dari compose.yaml (butuh Docker)
```

## Test

Docker wajib tersedia (Testcontainers).

```bash
./mvnw verify                                                   # unit (Surefire, *Test) + IT/API/BDD (Failsafe, *IT)
./mvnw verify -Dit.test=AccountApiIT                            # satu kelas API test
./mvnw verify -Dit.test='*ApiIT'                                # semua API test
./mvnw verify -Dit.test=CucumberSuiteIT                         # skenario BDD saja
./mvnw verify -Dit.test=CucumberSuiteIT -Dcucumber.filter.tags="@posting"
./mvnw verify -Dit.test=CucumberSuiteIT -Dcucumber.filter.tags="@api-pw"   # TC-01 & TC-02 Playwright
./mvnw verify -Dit.test=CucumberSuiteIT -Dcucumber.filter.tags="@ui"       # UI Playwright (browser Chromium)
```

### Playwright UI (`@ui`)

Secara default skenario UI menguji halaman `/accounts` dari aplikasi yang dijalankan `@SpringBootTest`.
Browser Chromium otomatis diunduh saat pertama kali dipakai, atau bisa diunduh manual:

```bash
./mvnw exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install --with-deps"

export UI_BASE_URL=http://localhost:3000            # opsional: uji frontend lain yang sudah berjalan
HEADED=true ./mvnw verify -Dit.test=CucumberSuiteIT -Dcucumber.filter.tags="@ui"   # lihat browser
PWDEBUG=1   ./mvnw verify -Dit.test=CucumberSuiteIT -Dcucumber.filter.tags="@ui"   # Playwright Inspector

# Buka trace skenario: timeline, screenshot, DOM, network, console
./mvnw exec:java -Dexec.mainClass=com.microsoft.playwright.CLI \
    -Dexec.args="show-trace target/traces/Kode_akun_duplikat_ditolak.zip"

# Rekam interaksi manual menjadi kode locator
./mvnw exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="codegen http://localhost:8080/accounts"
```

Laporan:

- `target/surefire-reports/`: unit test
- `target/failsafe-reports/`: API test & BDD
- `target/cucumber-report.html`: laporan skenario BDD
- `target/traces/*.zip`: trace Playwright per skenario UI
