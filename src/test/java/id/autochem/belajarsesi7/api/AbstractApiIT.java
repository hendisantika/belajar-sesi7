package id.autochem.belajarsesi7.api;

import id.autochem.belajarsesi7.TestcontainersConfiguration;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.path.json.config.JsonPathConfig.NumberReturnType;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.config.JsonConfig.jsonConfig;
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
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)        // PostgreSQL asli + Flyway
abstract class AbstractApiIT {

    @LocalServerPort int port;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/api/v1";
        RestAssured.config = RestAssuredConfig.config().jsonConfig(
                jsonConfig().numberReturnType(NumberReturnType.BIG_DECIMAL));
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        // Data transaksi dibersihkan; COA dari migrasi seed tetap ada
        jdbc.execute("TRUNCATE ledger_entry, journal_line, journal_entry"
                + " RESTART IDENTITY CASCADE");
        jdbc.update("UPDATE account SET active = TRUE");
    }

    // ---- helper pembuat payload JSON (Map) ----

    @SafeVarargs
    static Map<String, Object> journal(String number, Map<String, Object>... lines) {
        return journal(number, LocalDate.now(), lines);
    }

    @SafeVarargs
    static Map<String, Object> journal(String number, LocalDate date, Map<String, Object>... lines) {
        return Map.of("number", number, "date", date.toString(), "description", "Jurnal " + number,
                "lines", List.of(lines));
    }

    static Map<String, Object> line(String accountCode, String debit, String credit) {
        return Map.of("accountCode", accountCode, "debit", debit, "credit", credit);
    }

    // ---- helper alur bisnis lewat HTTP ----

    Long createApprovedJournal(String number, String debitCode, String creditCode, String amount) {
        return createApprovedJournal(number, LocalDate.now(), debitCode, creditCode, amount);
    }

    Long createApprovedJournal(String number, LocalDate date, String debitCode, String creditCode, String amount) {
        Number id = given().contentType(JSON)
                .body(journal(number, date, line(debitCode, amount, "0"), line(creditCode, "0", amount)))
                .when().post("/journals")
                .then().statusCode(201)
                .extract().path("id");
        given().when().post("/journals/{id}/approve", id.longValue()).then().statusCode(200);
        return id.longValue();
    }

    Long createAndPost(String number, String debitCode, String creditCode, String amount) {
        Long id = createApprovedJournal(number, debitCode, creditCode, amount);
        given().header("Idempotency-Key", "post-" + number)
                .when().post("/journals/{id}/post", id)
                .then().statusCode(200);
        return id;
    }
}
