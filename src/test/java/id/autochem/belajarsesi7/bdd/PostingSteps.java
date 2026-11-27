package id.autochem.belajarsesi7.bdd;

import id.autochem.belajarsesi7.period.service.PeriodService;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Created by IntelliJ IDEA.
 * Project : belajar-sesi7
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 27/11/26
 * Time: 20.33
 */
public class PostingSteps {

    @LocalServerPort int port;
    @Autowired TestDataFactory data;                          // helper: buat akun & jurnal
    @Autowired PeriodService periods;
    @Autowired JdbcTemplate jdbc;
    private Response response;

    @Given("akun {string} dan {string} aktif")
    public void akunAktif(String first, String second) {
        for (String code : new String[]{first, second}) {
            Boolean active = jdbc.queryForObject("select active from account where code = ?", Boolean.class, code);
            assertThat(active).as("akun %s aktif", code).isTrue();
        }
    }

    @Given("jurnal {string} berstatus APPROVED dengan baris:")
    public void jurnalApproved(String number, DataTable lines) {
        data.approvedJournal(number, LocalDate.now(), lines.asMaps());
    }

    @Given("periode bulan lalu sudah dikunci")
    public void periodeBulanLaluDikunci() {
        periods.lock(YearMonth.now().minusMonths(1), "admin");
    }

    @And("jurnal {string} bulan lalu berstatus APPROVED")
    public void jurnalBulanLaluApproved(String number) {
        data.approvedJournal(number, LocalDate.now().minusMonths(1), "1101", "4101", new BigDecimal("100000"));
    }

    @When("accountant memposting jurnal {string}")
    public void posting(String number) {
        response = given().port(port).basePath("/api/v1")
                .header("Idempotency-Key", "post-" + number)
                .post("/journals/{id}/post", data.idOf(number));
    }

    @Then("status jurnal {string} menjadi POSTED")
    public void statusPosted(String number) {
        response.then().statusCode(200);
        String status = jdbc.queryForObject("select status from journal_entry where number = ?", String.class, number);
        assertThat(status).isEqualTo("POSTED");
    }

    @And("saldo akun {string} adalah {long}")
    public void saldoAkun(String code, long saldo) {
        String today = LocalDate.now().toString();
        BigDecimal closing = given().port(port).basePath("/api/v1")
                .queryParam("from", today).queryParam("to", today)
                .get("/ledger/{code}", code)
                .then().statusCode(200)
                .extract().jsonPath().getObject("closingBalance", BigDecimal.class);
        assertThat(closing).isEqualByComparingTo(BigDecimal.valueOf(saldo));
    }

    @Then("posting ditolak dengan status {int}")
    public void postingDitolak(int status) {
        response.then().statusCode(status);
        assertThat(response.jsonPath().getString("detail")).contains("dikunci");
    }
}
