package id.autochem.belajarsesi7.report.service;

import id.autochem.belajarsesi7.coa.model.AccountType;
import id.autochem.belajarsesi7.ledger.repository.LedgerRepository;
import id.autochem.belajarsesi7.report.api.TrialBalanceResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.when;

/**
 * Created by IntelliJ IDEA.
 * Project : belajar-sesi7
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 01/12/26
 * Time: 15.18
 */
@ExtendWith(MockitoExtension.class)
class TrialBalanceServiceTest {

    private static final LocalDate AS_OF = LocalDate.of(2026, 11, 30);

    @Mock LedgerRepository ledger;
    @InjectMocks TrialBalanceService service;

    private static Object[] row(String code, String name, AccountType type, String debit, String credit) {
        return new Object[]{code, name, type, new BigDecimal(debit), new BigDecimal(credit)};
    }

    @Test
    void saldo_dihitung_sesuai_saldo_normal_dan_total_seimbang() {
        when(ledger.trialBalance(AS_OF)).thenReturn(List.of(
                row("1101", "Kas", AccountType.ASSET, "900000", "100000"),
                row("2101", "Utang Usaha", AccountType.LIABILITY, "0", "300000"),
                row("4101", "Penjualan", AccountType.REVENUE, "0", "700000"),
                row("5101", "Beban Gaji", AccountType.EXPENSE, "200000", "0")));

        TrialBalanceResponse res = service.trialBalance(AS_OF);

        assertThat(res.rows())
                .extracting(TrialBalanceResponse.Row::accountCode, TrialBalanceResponse.Row::balance)
                .containsExactly(
                        tuple("1101", new BigDecimal("800000")),    // debit normal: debit - kredit
                        tuple("2101", new BigDecimal("300000")),    // kredit normal: kredit - debit
                        tuple("4101", new BigDecimal("700000")),
                        tuple("5101", new BigDecimal("200000")));
        assertThat(res.totalDebit()).isEqualByComparingTo("1100000");
        assertThat(res.totalCredit()).isEqualByComparingTo("1100000");
        assertThat(res.balanced()).isTrue();
        assertThat(res.asOf()).isEqualTo(AS_OF);
    }

    @Test
    void total_tidak_sama_ditandai_tidak_seimbang() {
        when(ledger.trialBalance(AS_OF)).thenReturn(List.<Object[]>of(
                row("1101", "Kas", AccountType.ASSET, "500000", "0"),
                row("4101", "Penjualan", AccountType.REVENUE, "0", "400000")));

        assertThat(service.trialBalance(AS_OF).balanced()).isFalse();
    }

    @Test
    void tanpa_data_ledger_total_nol_dan_seimbang() {
        when(ledger.trialBalance(AS_OF)).thenReturn(List.of());

        TrialBalanceResponse res = service.trialBalance(AS_OF);

        assertThat(res.rows()).isEmpty();
        assertThat(res.totalDebit()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(res.balanced()).isTrue();
    }
}
