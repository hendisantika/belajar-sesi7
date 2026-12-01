package id.autochem.belajarsesi7.ledger.service;

import id.autochem.belajarsesi7.coa.model.Account;
import id.autochem.belajarsesi7.coa.model.AccountType;
import id.autochem.belajarsesi7.coa.repository.AccountRepository;
import id.autochem.belajarsesi7.common.error.ResourceNotFoundException;
import id.autochem.belajarsesi7.journal.model.JournalEntry;
import id.autochem.belajarsesi7.journal.model.JournalLine;
import id.autochem.belajarsesi7.ledger.api.LedgerResponse;
import id.autochem.belajarsesi7.ledger.model.LedgerEntry;
import id.autochem.belajarsesi7.ledger.repository.LedgerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
class LedgerServiceTest {

    private static final LocalDate FROM = LocalDate.of(2026, 11, 1);
    private static final LocalDate TO = LocalDate.of(2026, 11, 30);

    @Mock AccountRepository accounts;
    @Mock LedgerRepository ledger;
    @InjectMocks LedgerService service;

    private static LedgerEntry entry(Account account, String number, LocalDate date, String debit, String credit) {
        JournalEntry journal = JournalEntry.draft(number, date);
        return LedgerEntry.from(journal, new JournalLine(account, new BigDecimal(debit), new BigDecimal(credit)));
    }

    private static LedgerEntry entry(Account account, String number, LocalDate date, String description,
                                     String debit, String credit) {
        JournalEntry journal = JournalEntry.draft(number, date, description);
        return LedgerEntry.from(journal, new JournalLine(account, new BigDecimal(debit), new BigDecimal(credit)));
    }

    @Test
    void akun_tidak_ditemukan() {
        when(accounts.findByCode("9999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.generalLedger("9999", FROM, TO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("9999");
    }

    @Test
    void akun_saldo_normal_debit_debit_menambah_kredit_mengurangi() {
        Account kas = Account.of("1101", "Kas", AccountType.ASSET);
        when(accounts.findByCode("1101")).thenReturn(Optional.of(kas));
        // id akun belum di-generate (null) karena tidak lewat database
        when(ledger.sumDebitBefore(null, FROM)).thenReturn(new BigDecimal("1000000"));
        when(ledger.sumCreditBefore(null, FROM)).thenReturn(new BigDecimal("200000"));
        when(ledger.findLines(null, FROM, TO)).thenReturn(List.of(
                entry(kas, "JV-001", FROM.plusDays(1), "500000", "0"),
                entry(kas, "JV-002", FROM.plusDays(2), "0", "300000")));

        LedgerResponse res = service.generalLedger("1101", FROM, TO);

        assertThat(res.openingBalance()).isEqualByComparingTo("800000");
        assertThat(res.lines()).extracting(LedgerResponse.Line::journalNumber, LedgerResponse.Line::balance)
                .containsExactly(
                        tuple("JV-001", new BigDecimal("1300000")),
                        tuple("JV-002", new BigDecimal("1000000")));
        assertThat(res.closingBalance()).isEqualByComparingTo("1000000");
        assertThat(res.lines().getFirst().description()).isEqualTo("JV-001");   // fallback ke nomor jurnal
    }

    @Test
    void akun_saldo_normal_kredit_kredit_menambah_debit_mengurangi() {
        Account penjualan = Account.of("4101", "Penjualan", AccountType.REVENUE);
        when(accounts.findByCode("4101")).thenReturn(Optional.of(penjualan));
        when(ledger.sumDebitBefore(null, FROM)).thenReturn(BigDecimal.ZERO);
        when(ledger.sumCreditBefore(null, FROM)).thenReturn(new BigDecimal("700000"));
        when(ledger.findLines(null, FROM, TO)).thenReturn(List.of(
                entry(penjualan, "JV-003", FROM.plusDays(3), "Penjualan tunai", "0", "250000"),
                entry(penjualan, "JV-004", FROM.plusDays(4), "50000", "0")));

        LedgerResponse res = service.generalLedger("4101", FROM, TO);

        assertThat(res.accountName()).isEqualTo("Penjualan");
        assertThat(res.lines().getFirst().description()).isEqualTo("Penjualan tunai");   // deskripsi jurnal dipakai
        assertThat(res.openingBalance()).isEqualByComparingTo("700000");
        assertThat(res.closingBalance()).isEqualByComparingTo("900000");
    }

    @Test
    void tanpa_mutasi_saldo_akhir_sama_dengan_saldo_awal() {
        Account beban = Account.of("5101", "Beban Gaji", AccountType.EXPENSE);
        when(accounts.findByCode("5101")).thenReturn(Optional.of(beban));
        when(ledger.sumDebitBefore(null, FROM)).thenReturn(new BigDecimal("150000"));
        when(ledger.sumCreditBefore(null, FROM)).thenReturn(BigDecimal.ZERO);
        when(ledger.findLines(null, FROM, TO)).thenReturn(List.of());

        LedgerResponse res = service.generalLedger("5101", FROM, TO);

        assertThat(res.lines()).isEmpty();
        assertThat(res.closingBalance()).isEqualByComparingTo(res.openingBalance());
    }
}
