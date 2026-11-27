package id.autochem.belajarsesi7.bdd;

import io.cucumber.java.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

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
public class DatabaseHooks {

    @Autowired JdbcTemplate jdbc;

    /** Setiap skenario mulai dari data transaksi kosong; COA hasil seed migrasi tetap ada. */
    @Before(order = 0)
    public void resetTransactionData() {
        jdbc.execute("TRUNCATE ledger_entry, journal_line, journal_entry RESTART IDENTITY CASCADE");
        jdbc.update("UPDATE account SET active = TRUE");
    }
}
