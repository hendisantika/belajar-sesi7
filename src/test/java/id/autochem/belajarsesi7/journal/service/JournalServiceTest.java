package id.autochem.belajarsesi7.journal.service;

import id.autochem.belajarsesi7.coa.model.Account;
import id.autochem.belajarsesi7.coa.model.AccountType;
import id.autochem.belajarsesi7.coa.repository.AccountRepository;
import id.autochem.belajarsesi7.common.error.DuplicateResourceException;
import id.autochem.belajarsesi7.common.error.ResourceNotFoundException;
import id.autochem.belajarsesi7.journal.api.JournalLineRequest;
import id.autochem.belajarsesi7.journal.api.JournalRequest;
import id.autochem.belajarsesi7.journal.api.JournalResponse;
import id.autochem.belajarsesi7.journal.model.JournalEntry;
import id.autochem.belajarsesi7.journal.model.JournalStatus;
import id.autochem.belajarsesi7.journal.repository.JournalEntryRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
class JournalServiceTest {

    private static final LocalDate TANGGAL = LocalDate.of(2026, 11, 20);

    @Mock JournalEntryRepository journals;
    @Mock AccountRepository accounts;
    @InjectMocks JournalService service;

    private static JournalLineRequest line(String code, String debit, String credit) {
        return new JournalLineRequest(code, new BigDecimal(debit), new BigDecimal(credit));
    }

    private static JournalRequest request(JournalLineRequest... lines) {
        return new JournalRequest("JV-001", TANGGAL, "Penjualan tunai", List.of(lines));
    }

    private void akunAktif(String code, AccountType type) {
        when(accounts.findByCode(code)).thenReturn(Optional.of(Account.of(code, "Akun " + code, type)));
    }

    @Test
    void jurnal_seimbang_disimpan_sebagai_draft() {
        akunAktif("1101", AccountType.ASSET);
        akunAktif("4101", AccountType.REVENUE);

        JournalResponse res = service.create(request(line("1101", "500000", "0"), line("4101", "0", "500000")));

        assertThat(res.status()).isEqualTo(JournalStatus.DRAFT);
        assertThat(res.totalDebit()).isEqualByComparingTo("500000");
        assertThat(res.lines()).extracting(JournalResponse.Line::accountCode).containsExactly("1101", "4101");
        verify(journals).saveAndFlush(any(JournalEntry.class));
    }

    @Test
    void nomor_jurnal_duplikat_ditolak() {
        when(journals.existsByNumber("JV-001")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request(line("1101", "1", "0"), line("4101", "0", "1"))))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("JV-001");
        verify(journals, never()).saveAndFlush(any());
    }

    @Test
    void akun_tidak_ditemukan_ditolak() {
        when(accounts.findByCode("9999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request(line("9999", "1", "0"), line("4101", "0", "1"))))
                .isInstanceOf(InvalidJournalException.class)
                .hasMessageContaining("tidak ditemukan");
    }

    @Test
    void akun_tidak_aktif_ditolak() {
        Account nonaktif = Account.of("1101", "Kas", AccountType.ASSET);
        nonaktif.deactivate();
        when(accounts.findByCode("1101")).thenReturn(Optional.of(nonaktif));

        assertThatThrownBy(() -> service.create(request(line("1101", "1", "0"), line("4101", "0", "1"))))
                .isInstanceOf(InvalidJournalException.class)
                .hasMessageContaining("tidak aktif");
    }

    @Test
    void baris_berisi_debit_dan_kredit_sekaligus_ditolak() {
        akunAktif("1101", AccountType.ASSET);

        assertThatThrownBy(() -> service.create(request(line("1101", "100", "100"), line("4101", "0", "1"))))
                .isInstanceOf(InvalidJournalException.class)
                .hasMessageContaining("1101");
        verify(journals, never()).saveAndFlush(any());
    }

    @Test
    void jurnal_tidak_seimbang_ditolak_setelah_disimpan_agar_di_rollback() {
        akunAktif("1101", AccountType.ASSET);
        akunAktif("4101", AccountType.REVENUE);

        assertThatThrownBy(() -> service.create(request(line("1101", "500000", "0"), line("4101", "0", "400000"))))
                .isInstanceOf(UnbalancedJournalException.class)
                .hasMessageContaining("500000")
                .hasMessageContaining("400000");
        verify(journals).saveAndFlush(any(JournalEntry.class));
    }

    @Test
    void get_mengembalikan_jurnal() {
        when(journals.findById(1L)).thenReturn(Optional.of(JournalEntry.draft("JV-009", TANGGAL)));

        assertThat(service.get(1L).number()).isEqualTo("JV-009");
    }

    @Test
    void get_jurnal_tidak_ada_menghasilkan_not_found() {
        when(journals.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void approve_jurnal_draft() {
        when(journals.findById(1L)).thenReturn(Optional.of(JournalEntry.draft("JV-010", TANGGAL)));

        assertThat(service.approve(1L, "supervisor").status()).isEqualTo(JournalStatus.APPROVED);
    }

    @Test
    void approve_jurnal_yang_bukan_draft_menghasilkan_state_exception() {
        JournalEntry approved = JournalEntry.draft("JV-011", TANGGAL);
        approved.approve("supervisor");
        when(journals.findById(1L)).thenReturn(Optional.of(approved));

        assertThatThrownBy(() -> service.approve(1L, "supervisor"))
                .isInstanceOf(JournalStateException.class)
                .hasMessageContaining("DRAFT");
    }
}
