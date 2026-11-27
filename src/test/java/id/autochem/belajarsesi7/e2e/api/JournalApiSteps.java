package id.autochem.belajarsesi7.e2e.api;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.RequestOptions;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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
/** TC-01 | API Sesi 4: POST /api/v1/journals */
public class JournalApiSteps {

    @Autowired ApiWorld world;
    @Autowired JdbcTemplate jdbc;

    @Given("API akuntansi siap diakses")
    public void apiSiap() {
        PlaywrightAssertions.assertThat(world.api().get("actuator/health")).isOK();
    }

    @When("accountant mengirim jurnal {string} dengan debit {long} dan kredit {long}")
    public void kirimJurnal(String number, long debit, long credit) {
        var payload = Map.of("number", number, "date", LocalDate.now().toString(),
                "lines", List.of(
                        Map.of("accountCode", "1101", "debit", debit, "credit", 0),
                        Map.of("accountCode", "4101", "debit", 0, "credit", credit)));
        world.responses().add(world.api().post("api/v1/journals",
                RequestOptions.create().setData(payload)));
    }

    @Then("respons berstatus {int} dengan pesan {string}")
    public void responsDitolak(int status, String pesan) {
        APIResponse r = world.responses().getLast();
        assertThat(r.status()).isEqualTo(status);                 // 400
        assertThat(r.text()).contains(pesan);                     // "...seimbang"
    }

    @Then("jurnal {string} tidak ada di database")
    public void tidakTersimpan(String number) {
        Integer count = jdbc.queryForObject(
                "select count(*) from journal_entry where number = ?",
                Integer.class, number);
        assertThat(count).isZero();                               // bukti rollback
    }
}
// assertThat = AssertJ; untuk APIResponse juga tersedia
// PlaywrightAssertions.assertThat(response).isOK()
