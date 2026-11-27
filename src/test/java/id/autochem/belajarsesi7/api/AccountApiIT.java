package id.autochem.belajarsesi7.api;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.patch;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.not;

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
class AccountApiIT extends AbstractApiIT {

    @Test
    void create_201_dan_location() {
        given().contentType(JSON).body(Map.of("code", "1301", "name", "Persediaan", "type", "ASSET"))
                .when().post("/accounts")
                .then().statusCode(201)
                .header("Location", containsString("/api/v1/accounts/"))
                .body("code", equalTo("1301"));
    }

    @Test
    void kode_duplikat_409() {
        given().contentType(JSON).body(Map.of("code", "1101", "name", "Kas", "type", "ASSET"))
                .when().post("/accounts")
                .then().statusCode(409).body("detail", containsString("1101"));
    }

    @Test
    void payload_invalid_400_dan_tidak_ada_404() {
        given().contentType(JSON).body(Map.of("code", "", "name", "Kas", "type", "ASSET"))
                .when().post("/accounts")
                .then().statusCode(400).body("errors", not(empty()));
        get("/accounts/{id}", 99_999).then().statusCode(404);
    }

    @Test
    void list_pagination_dan_deactivate() {
        given().queryParam("page", 0).queryParam("size", 5).queryParam("sort", "code")
                .when().get("/accounts")
                .then().statusCode(200).body("content.size()", equalTo(5))
                .body("page.totalElements", greaterThanOrEqualTo(13));       // seed COA

        Long id = jdbc.queryForObject("select id from account where code='5101'", Long.class);
        patch("/accounts/{id}/deactivate", id).then().statusCode(204);
        get("/accounts/{id}", id).then().body("active", equalTo(false));
    }
}
