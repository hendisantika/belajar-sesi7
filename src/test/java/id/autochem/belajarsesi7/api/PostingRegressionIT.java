package id.autochem.belajarsesi7.api;

import id.autochem.belajarsesi7.journal.service.PostingService;
import id.autochem.belajarsesi7.ledger.repository.LedgerRepository;
import id.autochem.belajarsesi7.period.service.PeriodLockedException;
import id.autochem.belajarsesi7.period.service.PeriodService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
/** Regresi: idempotency & period lock dijalankan otomatis di setiap build. */
class PostingRegressionIT extends AbstractApiIT {

    @Autowired PostingService postingService;
    @Autowired PeriodService periodService;
    @Autowired LedgerRepository ledgerRepo;

    PostingApi postingApi;
    int sequence;

    @BeforeEach
    void initPostingApi() {
        postingApi = (id, key) -> postingService.post(id, "accountant", key);
    }

    @Test
    void posting_ulang_dengan_key_sama_tidak_menggandakan_saldo() {
        Long id = givenApprovedJournal("1101", "4101", "250000");

        postingApi.post(id, "key-123");
        postingApi.post(id, "key-123");                    // retry / klik ganda

        assertThat(ledgerRepo.countByJournalId(id)).isEqualTo(2);   // 2 baris saja
        assertThat(balanceOf("1101")).isEqualByComparingTo("250000");
    }

    @Test
    void posting_ke_periode_terkunci_ditolak() {
        periodService.lock(YearMonth.of(2026, 10), "admin");
        Long id = givenApprovedJournalOn(LocalDate.of(2026, 10, 15));

        assertThatThrownBy(() -> postingApi.post(id, "key-456"))
                .isInstanceOf(PeriodLockedException.class);
        assertThat(ledgerRepo.countByJournalId(id)).isZero();
    }

    // ---- helper ----

    @FunctionalInterface
    interface PostingApi {
        void post(Long journalId, String idempotencyKey);
    }

    Long givenApprovedJournal(String debitCode, String creditCode, String amount) {
        return createApprovedJournal("JV-R" + (++sequence), debitCode, creditCode, amount);
    }

    Long givenApprovedJournalOn(LocalDate date) {
        return createApprovedJournal("JV-R" + (++sequence), date, "1101", "4101", "100000");
    }

    BigDecimal balanceOf(String code) {
        return jdbc.queryForObject("""
                select coalesce(sum(e.debit - e.credit), 0) from ledger_entry e
                join account a on a.id = e.account_id where a.code = ?""", BigDecimal.class, code);
    }
}
