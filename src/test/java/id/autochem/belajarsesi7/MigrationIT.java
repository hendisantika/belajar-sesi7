package id.autochem.belajarsesi7;

import id.autochem.belajarsesi7.coa.repository.AccountRepository;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Arrays;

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
@SpringBootTest
@Testcontainers
class MigrationIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer pg = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired Flyway flyway;
    @Autowired AccountRepository accounts;

    @Test
    void semua_migrasi_berhasil_dan_tidak_ada_yang_pending() {
        assertThat(flyway.info().pending()).isEmpty();
        // Format versi: Vx_DDMMYYYY_HHMM -> major version = x
        assertThat(flyway.info().current().getVersion().getMajorAsString()).isEqualTo("3");
    }

    @Test
    void nama_file_migrasi_mengikuti_format_tim() {
        assertThat(Arrays.stream(flyway.info().applied()).map(MigrationInfo::getScript))
                .isNotEmpty()
                .allMatch(script -> script.matches("V\\d+_\\d{8}_\\d{4}__[a-z0-9_]+\\.sql"));
    }

    @Test
    void seed_coa_tersedia() {
        assertThat(accounts.findByCode("1101")).isPresent();
        assertThat(accounts.count()).isGreaterThanOrEqualTo(13);
    }
}
