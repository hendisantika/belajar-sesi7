package id.autochem.belajarsesi7.e2e.api;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import id.autochem.belajarsesi7.bdd.TestDataFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;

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
/** TC-02 | API Sesi 5: POST /journals/{id}/post + GET /ledger/{code} */
public class PostingApiSteps {

    @Autowired ApiWorld world;
    @Autowired TestDataFactory data;                          // helper data test
    @Autowired JsonMapper json;

    @Given("jurnal {string} sebesar {long} berstatus APPROVED")
    public void jurnalApproved(String number, long amount) {
        data.approvedJournal(number, LocalDate.now(), "1101", "4101",
                BigDecimal.valueOf(amount));
    }

    @When("accountant memposting jurnal {string} dua kali dengan key {string}")
    public void postingDuaKali(String number, String key) {
        String url = "api/v1/journals/" + data.idOf(number) + "/post";
        for (int i = 0; i < 2; i++) {                             // simulasi retry
            world.responses().add(world.api().post(url,
                    RequestOptions.create().setHeader("Idempotency-Key", key)));
        }
    }

    @Then("kedua respons berstatus {int}")
    public void keduaOk(int status) {
        assertThat(world.responses()).extracting(APIResponse::status)
                .containsOnly(status);                            // 200, 200
    }

    @Then("general ledger akun {string} berisi {int} baris dengan saldo {long}")
    public void cekLedger(String code, int rows, long saldo) {
        LocalDate today = LocalDate.now();
        APIResponse r = world.api().get("api/v1/ledger/" + code, RequestOptions.create()
                .setQueryParam("from", today.withDayOfMonth(1).toString())
                .setQueryParam("to", today.toString()));
        JsonNode gl = json.readTree(r.body());
        assertThat(gl.get("lines").size()).isEqualTo(rows);             // tidak dobel
        assertThat(gl.get("closingBalance").decimalValue())
                .isEqualByComparingTo(BigDecimal.valueOf(saldo));       // 750000
    }
}
