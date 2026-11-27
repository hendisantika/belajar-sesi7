package id.autochem.belajarsesi7.journal.service;

import id.autochem.belajarsesi7.common.error.ResourceNotFoundException;
import id.autochem.belajarsesi7.journal.api.JournalResponse;
import id.autochem.belajarsesi7.journal.model.IdempotencyKey;
import id.autochem.belajarsesi7.journal.model.JournalEntry;
import id.autochem.belajarsesi7.journal.model.JournalLine;
import id.autochem.belajarsesi7.journal.model.JournalStatus;
import id.autochem.belajarsesi7.journal.repository.IdempotencyKeyRepository;
import id.autochem.belajarsesi7.journal.repository.JournalEntryRepository;
import id.autochem.belajarsesi7.ledger.model.LedgerEntry;
import id.autochem.belajarsesi7.ledger.repository.LedgerRepository;
import id.autochem.belajarsesi7.period.service.PeriodService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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
@Service
@RequiredArgsConstructor
public class PostingService {

    private final JournalEntryRepository entries;
    private final LedgerRepository ledger;
    private final PeriodService periods;
    private final IdempotencyKeyRepository idempotencyKeys;

    @Transactional
    public JournalResponse post(Long journalId, String user) {
        return post(journalId, user, null);
    }

    /**
     * Memposting jurnal APPROVED ke general ledger.
     * <ul>
     *     <li>Baris jurnal dikunci (SELECT ... FOR UPDATE) sehingga request ganda diproses berurutan.</li>
     *     <li>Request ulang dengan Idempotency-Key yang sama, atau jurnal yang sudah POSTED,
     *     mengembalikan hasil yang sama tanpa menambah baris ledger.</li>
     * </ul>
     */
    @Transactional
    public JournalResponse post(Long journalId, String user, String idempotencyKey) {
        JournalEntry entry = entries.findByIdForUpdate(journalId)
                .orElseThrow(() -> new ResourceNotFoundException("Jurnal dengan id " + journalId + " tidak ditemukan"));

        if (idempotencyKey != null) {
            Optional<IdempotencyKey> existing = idempotencyKeys.findById(idempotencyKey);
            if (existing.isPresent()) {
                if (!existing.get().getJournalId().equals(journalId)) {
                    throw new JournalStateException("Idempotency-Key " + idempotencyKey
                            + " sudah dipakai untuk jurnal lain");
                }
                return JournalResponse.from(entry);
            }
        }
        if (entry.isPosted()) {
            return JournalResponse.from(entry);
        }
        if (entry.getStatus() != JournalStatus.APPROVED) {
            throw new JournalStateException("Jurnal " + entry.getNumber()
                    + " harus berstatus APPROVED sebelum diposting (status: " + entry.getStatus() + ")");
        }
        if (!entry.isBalanced()) {
            throw new UnbalancedJournalException(entry.getNumber(), entry.totalDebit(), entry.totalCredit());
        }
        periods.ensureOpen(entry.getDate());

        for (JournalLine line : entry.getLines()) {
            ledger.save(LedgerEntry.from(entry, line));
        }
        entry.markPosted(user);
        if (idempotencyKey != null) {
            idempotencyKeys.save(new IdempotencyKey(idempotencyKey, journalId));
        }
        return JournalResponse.from(entry);
    }
}
