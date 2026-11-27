package id.autochem.belajarsesi7.api;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.post;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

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
class ReportApiIT extends AbstractApiIT {

    @Test
    void trial_balance_seimbang() {
        createAndPost("JV-020", "1101", "4101", "1000000");   // kas / pendapatan
        createAndPost("JV-021", "5101", "1101", "250000");    // beban gaji / kas

        given().queryParam("asOf", LocalDate.now().toString())
                .when().get("/reports/trial-balance")
                .then().statusCode(200)
                .body("totalDebit", comparesEqualTo(new BigDecimal("1250000")))
                .body("totalCredit", comparesEqualTo(new BigDecimal("1250000")))
                .body("balanced", equalTo(true));
    }

    @Test
    void posting_ke_periode_terkunci_409() {
        LocalDate lastMonth = LocalDate.now().minusMonths(1);
        Long id = createApprovedJournal("JV-030", lastMonth, "1101", "4101", "100000");

        post("/periods/{p}/lock", YearMonth.from(lastMonth).toString())
                .then().statusCode(204);

        given().header("Idempotency-Key", "post-JV-030")
                .when().post("/journals/{id}/post", id)
                .then().statusCode(409).body("detail", containsString("dikunci"));
    }
    // Pakai bulan lalu agar lock tidak mengganggu test lain di bulan berjalan
}
