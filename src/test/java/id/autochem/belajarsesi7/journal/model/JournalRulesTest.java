package id.autochem.belajarsesi7.journal.model;

import id.autochem.belajarsesi7.coa.model.Account;
import id.autochem.belajarsesi7.coa.model.AccountType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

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
@DisplayName("Aturan jurnal (double-entry)")
class JournalRulesTest {

    private final Account kas = Account.of("1101", "Kas", AccountType.ASSET);
    private final Account pendapatan = Account.of("4101", "Pendapatan Jasa", AccountType.REVENUE);

    @ParameterizedTest(name = "debit={0}, kredit={1} -> seimbang={2}")
    @CsvSource({
            "100000, 100000, true",
            "100000,  90000, false",
            "     0,      0, false",
            "100.50, 100.5,  true"      // beda scale, nilai sama
    })
    void aturan_jurnal_seimbang(String debit, String credit, boolean expected) {
        JournalEntry j = JournalEntry.draft("JV-T", LocalDate.now());
        j.addLine(new JournalLine(kas, new BigDecimal(debit), BigDecimal.ZERO));
        j.addLine(new JournalLine(pendapatan, BigDecimal.ZERO, new BigDecimal(credit)));

        assertThat(j.isBalanced()).isEqualTo(expected);
    }

    @ParameterizedTest(name = "debit={0}, kredit={1} -> baris valid={2}")
    @CsvSource({
            "1000,    0, true",
            "   0, 1000, true",
            "   0,    0, false",
            "1000, 1000, false",
            "-500,    0, false",
            "   0, -500, false"
    })
    void satu_baris_hanya_debit_atau_kredit(String debit, String credit, boolean expected) {
        JournalLine line = new JournalLine(kas, new BigDecimal(debit), new BigDecimal(credit));

        assertThat(line.isValidSide()).isEqualTo(expected);
    }

    @Test
    void approve_lalu_posting_mengubah_status() {
        JournalEntry j = JournalEntry.draft("JV-T", LocalDate.now());

        j.approve("supervisor");
        assertThat(j.getStatus()).isEqualTo(JournalStatus.APPROVED);

        j.markPosted("budi");
        assertThat(j.getStatus()).isEqualTo(JournalStatus.POSTED);
        assertThat(j.getPostedBy()).isEqualTo("budi");
        assertThat(j.getPostedAt()).isNotNull();
    }

    @Test
    void debit_atau_kredit_null_dianggap_nol() {
        JournalLine line = new JournalLine(kas, null, null);

        assertThat(line.getDebit()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(line.getCredit()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(line.isValidSide()).isFalse();
    }

    @Test
    void posting_jurnal_yang_belum_approved_ditolak_oleh_model() {
        JournalEntry j = JournalEntry.draft("JV-T", LocalDate.now());

        assertThatThrownBy(() -> j.markPosted("budi"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("APPROVED");
        assertThat(j.isPosted()).isFalse();
    }
}
