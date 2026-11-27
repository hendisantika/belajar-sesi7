package id.autochem.belajarsesi7.api;

import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.assertj.core.api.Assertions.assertThat;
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
class JournalApiIT extends AbstractApiIT {

    @Test
    void jurnal_seimbang_201_berstatus_draft() {
        given().contentType(JSON)
                .body(journal("JV-001", line("1101", "500000", "0"), line("4101", "0", "500000")))
                .when().post("/journals")
                .then().statusCode(201).body("status", equalTo("DRAFT"));
    }

    @Test
    void jurnal_tidak_seimbang_400_dan_tidak_tersimpan() {
        given().contentType(JSON)
                .body(journal("JV-002", line("1101", "500000", "0"), line("4101", "0", "450000")))
                .when().post("/journals")
                .then().statusCode(400).body("detail", containsString("seimbang"));
        assertThat(jdbc.queryForObject("select count(*) from journal_entry"
                + " where number = 'JV-002'", Integer.class)).isZero();      // rollback
    }

    @Test
    void akun_tidak_aktif_ditolak_400() {
        jdbc.update("UPDATE account SET active = FALSE WHERE code = '4101'");
        given().contentType(JSON)
                .body(journal("JV-003", line("1101", "100000", "0"), line("4101", "0", "100000")))
                .when().post("/journals")
                .then().statusCode(400).body("detail", containsString("tidak aktif"));
    }
}
// journal(...) dan line(...): helper pembuat payload JSON (Map)
