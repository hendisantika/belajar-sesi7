package id.autochem.belajarsesi7.bdd;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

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
public class JournalValidationSteps {

    private static final AtomicInteger SEQ = new AtomicInteger();

    @LocalServerPort int port;
    private Response response;

    @When("accountant membuat jurnal dengan debit {bigdecimal} dan kredit {bigdecimal}")
    public void membuatJurnal(BigDecimal debit, BigDecimal credit) {
        Map<String, Object> payload = Map.of(
                "number", "JV-V" + SEQ.incrementAndGet(),
                "date", LocalDate.now().toString(),
                "lines", List.of(
                        Map.of("accountCode", "1101", "debit", debit, "credit", BigDecimal.ZERO),
                        Map.of("accountCode", "4101", "debit", BigDecimal.ZERO, "credit", credit)));
        response = given().port(port).basePath("/api/v1").contentType(JSON).body(payload)
                .post("/journals");
    }

    @Then("respons API berstatus {int}")
    public void responsBerstatus(int status) {
        response.then().statusCode(status);
    }
}
