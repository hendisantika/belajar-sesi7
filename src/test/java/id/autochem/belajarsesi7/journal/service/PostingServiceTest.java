package id.autochem.belajarsesi7.journal.service;

import id.autochem.belajarsesi7.common.error.ResourceNotFoundException;
import id.autochem.belajarsesi7.journal.model.IdempotencyKey;
import id.autochem.belajarsesi7.journal.model.JournalEntry;
import id.autochem.belajarsesi7.journal.model.JournalStatus;
import id.autochem.belajarsesi7.journal.repository.IdempotencyKeyRepository;
import id.autochem.belajarsesi7.journal.repository.JournalEntryRepository;
import id.autochem.belajarsesi7.ledger.model.LedgerEntry;
import id.autochem.belajarsesi7.ledger.repository.LedgerRepository;
import id.autochem.belajarsesi7.period.service.PeriodLockedException;
import id.autochem.belajarsesi7.period.service.PeriodService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static id.autochem.belajarsesi7.journal.service.JournalEntryFixture.approvedEntry;
import static id.autochem.belajarsesi7.journal.service.JournalEntryFixture.draftEntry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
@ExtendWith(MockitoExtension.class)
class PostingServiceTest {

    @Mock JournalEntryRepository entries;
    @Mock LedgerRepository ledger;
    @Mock PeriodService periods;
    @Mock IdempotencyKeyRepository idempotencyKeys;
    @InjectMocks PostingService service;

    // Gaya 1: captor sebagai field, dibuat otomatis oleh MockitoExtension (aman untuk tipe generik)
    @Captor ArgumentCaptor<LedgerEntry> ledgerCaptor;

    @Test
    void menolak_jurnal_tidak_seimbang() {
        JournalEntry e = approvedEntry()
                .debit("1101", "100000")
                .credit("4101", "90000")
                .build();
        when(entries.findByIdForUpdate(1L)).thenReturn(Optional.of(e));

        assertThatThrownBy(() -> service.post(1L, "budi"))
                .isInstanceOf(UnbalancedJournalException.class);
        verify(ledger, never()).save(any());
    }

    @Test
    void jurnal_seimbang_diposting_ke_ledger() {
        JournalEntry e = approvedEntry()
                .debit("1101", "500000")
                .credit("4101", "500000")
                .build();
        when(entries.findByIdForUpdate(1L)).thenReturn(Optional.of(e));

        var result = service.post(1L, "budi", "key-1");

        assertThat(result.status()).isEqualTo(JournalStatus.POSTED);
        verify(ledger, times(2)).save(any());
        verify(idempotencyKeys).save(any(IdempotencyKey.class));
    }

    @Test
    void baris_ledger_yang_disimpan_sesuai_baris_jurnal() {
        JournalEntry e = approvedEntry()
                .debit("1101", "750000")
                .credit("4101", "750000")
                .build();
        when(entries.findByIdForUpdate(1L)).thenReturn(Optional.of(e));

        service.post(1L, "budi");

        // Tangkap SEMUA argumen yang dikirim ke ledger.save(...), bukan sekadar any()
        verify(ledger, times(2)).save(ledgerCaptor.capture());
        List<LedgerEntry> saved = ledgerCaptor.getAllValues();

        assertThat(saved)
                .allSatisfy(le -> {
                    assertThat(le.getJournal()).isSameAs(e);
                    assertThat(le.getDate()).isEqualTo(e.getDate());
                })
                .extracting(le -> le.getAccount().getCode(), LedgerEntry::getDebit, LedgerEntry::getCredit)
                .containsExactly(
                        tuple("1101", new BigDecimal("750000"), BigDecimal.ZERO),
                        tuple("4101", BigDecimal.ZERO, new BigDecimal("750000")));
    }

    @Test
    void idempotency_key_disimpan_dengan_key_dan_journal_id_yang_benar() {
        JournalEntry e = approvedEntry()
                .debit("1101", "100000")
                .credit("4101", "100000")
                .build();
        when(entries.findByIdForUpdate(42L)).thenReturn(Optional.of(e));

        service.post(42L, "budi", "key-abc");

        // Gaya 2: captor lokal lewat ArgumentCaptor.forClass(...)
        ArgumentCaptor<IdempotencyKey> keyCaptor = ArgumentCaptor.forClass(IdempotencyKey.class);
        verify(idempotencyKeys).save(keyCaptor.capture());

        IdempotencyKey saved = keyCaptor.getValue();   // satu panggilan -> getValue()
        assertThat(saved.getKey()).isEqualTo("key-abc");
        assertThat(saved.getJournalId()).isEqualTo(42L);
    }

    @Test
    void posting_dijalankan_dengan_urutan_yang_benar() {
        JournalEntry e = approvedEntry()
                .debit("1101", "200000")
                .credit("4101", "200000")
                .build();
        when(entries.findByIdForUpdate(1L)).thenReturn(Optional.of(e));

        service.post(1L, "budi", "key-order");

        // InOrder hanya memeriksa mock yang didaftarkan di sini, lintas beberapa mock sekaligus
        InOrder inOrder = inOrder(entries, idempotencyKeys, periods, ledger);
        inOrder.verify(entries).findByIdForUpdate(1L);           // 1. kunci jurnal dulu
        inOrder.verify(idempotencyKeys).findById("key-order");   // 2. cek request ganda
        inOrder.verify(periods).ensureOpen(e.getDate());         // 3. periode harus terbuka SEBELUM menulis ledger
        inOrder.verify(ledger, times(2)).save(any());            // 4. tulis baris ledger
        inOrder.verify(idempotencyKeys).save(any(IdempotencyKey.class)); // 5. simpan key paling akhir
        inOrder.verifyNoMoreInteractions();                      // tidak ada panggilan lain setelahnya
    }

    // ---------------------------------------------------------------------
    // Gaya BDDMockito: given / willReturn / willThrow / then().should()
    // Isinya sama dengan Mockito klasik, hanya penamaannya mengikuti
    // struktur given-when-then sehingga test lebih mudah dibaca.
    // ---------------------------------------------------------------------

    @Test
    void bdd_jurnal_seimbang_diposting_ke_ledger() {
        // given
        JournalEntry e = approvedEntry()
                .debit("1101", "300000")
                .credit("4101", "300000")
                .build();
        given(entries.findByIdForUpdate(1L)).willReturn(Optional.of(e));   // = when(...).thenReturn(...)

        // when
        var result = service.post(1L, "budi", "key-bdd");

        // then
        assertThat(result.status()).isEqualTo(JournalStatus.POSTED);
        then(periods).should().ensureOpen(e.getDate());                     // = verify(periods).ensureOpen(...)
        then(ledger).should(times(2)).save(any());                          // = verify(ledger, times(2)).save(...)
        then(idempotencyKeys).should().save(any(IdempotencyKey.class));
    }

    @Test
    void bdd_menolak_posting_ke_periode_terkunci() {
        // given
        JournalEntry e = approvedEntry()
                .debit("1101", "100000")
                .credit("4101", "100000")
                .build();
        given(entries.findByIdForUpdate(1L)).willReturn(Optional.of(e));
        willThrow(new PeriodLockedException(YearMonth.from(e.getDate())))   // = doThrow(...).when(periods)...
                .given(periods).ensureOpen(e.getDate());

        // when + then
        assertThatThrownBy(() -> service.post(1L, "budi"))
                .isInstanceOf(PeriodLockedException.class);
        then(ledger).should(never()).save(any());                           // = verify(ledger, never()).save(...)
    }

    @Test
    void bdd_request_ulang_tidak_menyentuh_ledger_dan_periode() {
        // given
        JournalEntry e = approvedEntry()
                .debit("1101", "100000")
                .credit("4101", "100000")
                .build();
        given(entries.findByIdForUpdate(1L)).willReturn(Optional.of(e));
        given(idempotencyKeys.findById("key-ulang"))
                .willReturn(Optional.of(new IdempotencyKey("key-ulang", 1L)));

        // when
        service.post(1L, "budi", "key-ulang");

        // then
        then(ledger).shouldHaveNoInteractions();                            // = verifyNoInteractions(ledger)
        then(periods).shouldHaveNoInteractions();
        then(idempotencyKeys).should().findById("key-ulang");
        then(idempotencyKeys).shouldHaveNoMoreInteractions();               // = verifyNoMoreInteractions(...): save() tidak dipanggil
    }

    @Test
    void menolak_jurnal_yang_belum_approved() {
        JournalEntry e = draftEntry()
                .debit("1101", "100000")
                .credit("4101", "100000")
                .build();
        when(entries.findByIdForUpdate(1L)).thenReturn(Optional.of(e));

        assertThatThrownBy(() -> service.post(1L, "budi"))
                .isInstanceOf(JournalStateException.class)
                .hasMessageContaining("APPROVED");
        verify(ledger, never()).save(any());
    }

    @Test
    void menolak_posting_ke_periode_terkunci() {
        JournalEntry e = approvedEntry()
                .debit("1101", "100000")
                .credit("4101", "100000")
                .build();
        when(entries.findByIdForUpdate(1L)).thenReturn(Optional.of(e));
        doThrow(new PeriodLockedException(YearMonth.from(e.getDate()))).when(periods).ensureOpen(e.getDate());

        assertThatThrownBy(() -> service.post(1L, "budi"))
                .isInstanceOf(PeriodLockedException.class)
                .hasMessageContaining("dikunci");
        verify(ledger, never()).save(any());
    }

    @Test
    void idempotency_key_yang_sama_tidak_memposting_ulang() {
        JournalEntry e = approvedEntry()
                .debit("1101", "100000")
                .credit("4101", "100000")
                .build();
        when(entries.findByIdForUpdate(1L)).thenReturn(Optional.of(e));
        when(idempotencyKeys.findById("key-123")).thenReturn(Optional.of(new IdempotencyKey("key-123", 1L)));

        service.post(1L, "budi", "key-123");

        verify(ledger, never()).save(any());
        verify(periods, never()).ensureOpen(any());
    }

    @Test
    void jurnal_tidak_ditemukan() {
        when(entries.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.post(99L, "budi"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void idempotency_key_milik_jurnal_lain_ditolak() {
        JournalEntry e = approvedEntry()
                .debit("1101", "100000")
                .credit("4101", "100000")
                .build();
        when(entries.findByIdForUpdate(1L)).thenReturn(Optional.of(e));
        when(idempotencyKeys.findById("key-x")).thenReturn(Optional.of(new IdempotencyKey("key-x", 2L)));

        assertThatThrownBy(() -> service.post(1L, "budi", "key-x"))
                .isInstanceOf(JournalStateException.class)
                .hasMessageContaining("jurnal lain");
        verify(ledger, never()).save(any());
    }

    @Test
    void jurnal_yang_sudah_posted_tidak_diposting_ulang() {
        JournalEntry e = approvedEntry()
                .debit("1101", "100000")
                .credit("4101", "100000")
                .build();
        e.markPosted("budi");
        when(entries.findByIdForUpdate(1L)).thenReturn(Optional.of(e));

        var result = service.post(1L, "andi");

        assertThat(result.status()).isEqualTo(JournalStatus.POSTED);
        verify(ledger, never()).save(any());
        verify(periods, never()).ensureOpen(any());
    }
}
