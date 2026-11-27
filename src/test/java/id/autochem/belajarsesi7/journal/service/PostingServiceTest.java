package id.autochem.belajarsesi7.journal.service;

import id.autochem.belajarsesi7.journal.model.IdempotencyKey;
import id.autochem.belajarsesi7.journal.model.JournalEntry;
import id.autochem.belajarsesi7.journal.model.JournalStatus;
import id.autochem.belajarsesi7.journal.repository.IdempotencyKeyRepository;
import id.autochem.belajarsesi7.journal.repository.JournalEntryRepository;
import id.autochem.belajarsesi7.ledger.repository.LedgerRepository;
import id.autochem.belajarsesi7.period.service.PeriodLockedException;
import id.autochem.belajarsesi7.period.service.PeriodService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.YearMonth;
import java.util.Optional;

import static id.autochem.belajarsesi7.journal.service.JournalEntryFixture.approvedEntry;
import static id.autochem.belajarsesi7.journal.service.JournalEntryFixture.draftEntry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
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
}
