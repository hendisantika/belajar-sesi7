package id.autochem.belajarsesi7.api;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static io.restassured.RestAssured.given;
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
class PostingApiIT extends AbstractApiIT {

    @Test
    void posting_idempotent_dan_saldo_general_ledger() {
        Long id = createApprovedJournal("JV-010", "1101", "4101", "750000");

        for (int i = 0; i < 2; i++) {                              // retry / klik ganda
            given().header("Idempotency-Key", "post-JV-010")
                    .when().post("/journals/{id}/post", id)
                    .then().statusCode(200);
        }

        LocalDate today = LocalDate.now();
        given().queryParam("from", today.withDayOfMonth(1).toString())
                .queryParam("to", today.toString())
                .when().get("/ledger/{code}", "1101")
                .then().statusCode(200).body("lines.size()", equalTo(1))    // tidak dobel
                .body("closingBalance", comparesEqualTo(new BigDecimal("750000")));
    }

    @Test
    void posting_jurnal_draft_ditolak_409() {
        Number id = given().contentType(io.restassured.http.ContentType.JSON)
                .body(journal("JV-011", line("1101", "100000", "0"), line("4101", "0", "100000")))
                .when().post("/journals")
                .then().statusCode(201).extract().path("id");

        given().when().post("/journals/{id}/post", id.longValue())
                .then().statusCode(409).body("detail", containsString("APPROVED"));
    }
}
