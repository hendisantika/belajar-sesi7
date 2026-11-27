package id.autochem.belajarsesi7.bdd;

import io.cucumber.java.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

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

    /** Kode akun hasil seed migrasi, diambil sekali sebelum skenario pertama mengubah data. */
    private static List<String> seedCodes;

    @Autowired JdbcTemplate jdbc;

    /**
     * Setiap skenario mulai dari data transaksi kosong. COA hasil seed migrasi tetap ada,
     * akun yang dibuat skenario sebelumnya (mis. lewat UI) dihapus.
     */
    @Before(order = 0)
    public void resetTransactionData() {
        jdbc.execute("TRUNCATE ledger_entry, journal_line, journal_entry RESTART IDENTITY CASCADE");
        if (seedCodes == null) {
            seedCodes = jdbc.queryForList("SELECT code FROM account", String.class);
        }
        jdbc.update("DELETE FROM account WHERE NOT (code = ANY (?))",
                ps -> ps.setArray(1, ps.getConnection().createArrayOf("varchar", seedCodes.toArray())));
        jdbc.update("UPDATE account SET active = TRUE");
    }
}
