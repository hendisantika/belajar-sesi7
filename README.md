# belajar-sesi7

[![CI](https://github.com/hendisantika/belajar-sesi7/actions/workflows/ci.yml/badge.svg)](https://github.com/hendisantika/belajar-sesi7/actions/workflows/ci.yml)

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

Prasyarat:

1. Docker wajib tersedia (Testcontainers).
2. Browser Chromium untuk Playwright harus diunduh **sekali per mesin/CI** sebelum `./mvnw verify`.
   Tanpa langkah ini skenario `@ui` gagal dengan error `Executable doesn't exist at .../ms-playwright/chromium_headless_shell-XXXX/...`.

```bash
./mvnw exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
# Linux/CI (Ubuntu): sekalian pasang dependency OS
./mvnw exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install --with-deps chromium"
```

Ulangi perintah ini setiap kali versi Playwright di `pom.xml` dinaikkan, karena tiap versi butuh build Chromium yang berbeda.

```bash
./mvnw verify                                                   # unit (Surefire, *Test) + IT/API/BDD (Failsafe, *IT)
./mvnw verify -Dit.test=AccountApiIT                            # satu kelas API test
./mvnw verify -Dit.test='*ApiIT'                                # semua API test
./mvnw verify -Dit.test=CucumberSuiteIT                         # skenario BDD saja
./mvnw verify -Dit.test=CucumberSuiteIT -Dcucumber.filter.tags="@posting"
./mvnw verify -Dit.test=CucumberSuiteIT -Dcucumber.filter.tags="@api-pw"   # TC-01 & TC-02 Playwright
./mvnw verify -Dit.test=CucumberSuiteIT -Dcucumber.filter.tags="@ui"       # UI Playwright (browser Chromium)
```

### Contoh Mockito

Unit test berjalan tanpa Docker/database. Semua dependency diganti mock.

```bash
./mvnw test -Dtest=PostingServiceTest                                   # satu kelas
./mvnw test -Dtest='PostingServiceTest#bdd_*'                           # contoh BDDMockito saja
./mvnw test -Dtest=PeriodServiceTest                                    # contoh @Spy
```

| Fitur | Test | Isi contoh |
|---|---|---|
| `@Mock` + `@InjectMocks`, `when`/`thenReturn`, `doThrow`, `verify`, `times`, `never` | `PostingServiceTest` (`menolak_*`, `jurnal_seimbang_*`) | Mockito murni dengan `MockitoExtension`, tanpa Spring |
| `@MockitoBean` + MockMvc | `AccountControllerTest` | Mock service di dalam slice test `@WebMvcTest` (pengganti `@MockBean` sejak Spring Boot 3.4) |
| `ArgumentCaptor` | `PostingServiceTest#baris_ledger_yang_disimpan_sesuai_baris_jurnal`, `#idempotency_key_disimpan_*` | Memeriksa isi objek yang dikirim ke mock (`@Captor` + `getAllValues()`, `ArgumentCaptor.forClass` + `getValue()`) |
| `InOrder` | `PostingServiceTest#posting_dijalankan_dengan_urutan_yang_benar` | Urutan panggilan lintas mock: lock jurnal, cek idempotency, `ensureOpen`, `ledger.save`, simpan key |
| BDDMockito | `PostingServiceTest#bdd_*` | `given`/`willReturn`, `willThrow().given()`, `then().should()`, `shouldHaveNoInteractions`, `shouldHaveNoMoreInteractions` |
| `@Spy` (partial mock) | `PeriodServiceTest` | Kode asli tetap berjalan, hanya `isLocked()` yang di-stub dengan `doReturn().when(spy)` |

Padanan Mockito klasik dan BDDMockito:

| Mockito klasik | BDDMockito |
|---|---|
| `when(x).thenReturn(y)` | `given(x).willReturn(y)` |
| `doThrow(e).when(mock).m()` | `willThrow(e).given(mock).m()` |
| `verify(mock).m()` | `then(mock).should().m()` |
| `verify(mock, never()).m()` | `then(mock).should(never()).m()` |
| `verifyNoInteractions(mock)` | `then(mock).shouldHaveNoInteractions()` |
| `verifyNoMoreInteractions(mock)` | `then(mock).shouldHaveNoMoreInteractions()` |

Catatan untuk `@Spy`: stub dengan `doReturn(x).when(spy).method()`, bukan `when(spy.method()).thenReturn(x)`.
Bentuk kedua sudah menjalankan method asli saat stubbing.

### Playwright UI (`@ui`)

Secara default skenario UI menguji halaman `/accounts` dari aplikasi yang dijalankan `@SpringBootTest`.
Pastikan Chromium sudah diunduh (lihat prasyarat di bagian [Test](#test)).

```bash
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

### Code coverage (JaCoCo)

JaCoCo memasang agent ke Surefire & Failsafe secara otomatis, jadi tidak perlu perintah tambahan:

```bash
./mvnw test                  # coverage unit test saja
./mvnw verify                # coverage unit + integration test (dan gabungannya)
open target/site/jacoco-merged/index.html     # macOS; Linux: xdg-open
```

| Laporan | Sumber data | Dibuat oleh |
|---|---|---|
| `target/site/jacoco/index.html` | unit test (`jacoco.exec`) | `./mvnw test` |
| `target/site/jacoco-it/index.html` | integration/API/BDD test (`jacoco-it.exec`) | `./mvnw verify` |
| `target/site/jacoco-merged/index.html` | gabungan keduanya (`jacoco-merged.exec`) | `./mvnw verify` |

Setiap laporan juga tersedia dalam format `jacoco.xml` (untuk SonarQube/CI) dan `jacoco.csv`.
Main class `BelajarSesi7Application` dikecualikan dari laporan.

**Batas minimum 99%.** Pada `./mvnw verify`, goal `jacoco:check` menggagalkan build bila coverage
instruction, line, atau branch di bawah 99%. Pengecekan dilakukan dua kali: untuk unit test saja (`check-unit`)
dan untuk gabungan unit + IT (`check-merged`). Batasnya bisa diubah lewat property `jacoco.minimum`:

```bash
./mvnw verify -Djacoco.minimum=0.90     # longgarkan sementara menjadi 90%
./mvnw verify -Djacoco.skip=true        # lewati JaCoCo (mis. saat menjalankan satu test saja)
```
