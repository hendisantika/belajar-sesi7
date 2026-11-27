package id.autochem.belajarsesi7.journal.service;

import id.autochem.belajarsesi7.coa.model.Account;
import id.autochem.belajarsesi7.coa.repository.AccountRepository;
import id.autochem.belajarsesi7.common.error.DuplicateResourceException;
import id.autochem.belajarsesi7.common.error.ResourceNotFoundException;
import id.autochem.belajarsesi7.journal.api.JournalLineRequest;
import id.autochem.belajarsesi7.journal.api.JournalRequest;
import id.autochem.belajarsesi7.journal.api.JournalResponse;
import id.autochem.belajarsesi7.journal.model.JournalEntry;
import id.autochem.belajarsesi7.journal.model.JournalLine;
import id.autochem.belajarsesi7.journal.repository.JournalEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class JournalService {

    private final JournalEntryRepository journals;
    private final AccountRepository accounts;

    /**
     * Jurnal disimpan lebih dulu, baru divalidasi keseimbangannya. Bila tidak seimbang,
     * exception membuat seluruh transaksi di-rollback sehingga tidak ada data yang tertinggal.
     */
    @Transactional
    public JournalResponse create(JournalRequest req) {
        if (journals.existsByNumber(req.number())) {
            throw new DuplicateResourceException("Jurnal dengan nomor " + req.number() + " sudah ada");
        }
        JournalEntry entry = JournalEntry.draft(req.number(), req.date(), req.description());
        for (JournalLineRequest l : req.lines()) {
            JournalLine line = new JournalLine(activeAccount(l.accountCode()), l.debit(), l.credit());
            if (!line.isValidSide()) {
                throw new InvalidJournalException("Baris akun " + l.accountCode()
                        + " harus berisi debit atau kredit (salah satu) bernilai positif");
            }
            entry.addLine(line);
        }
        journals.saveAndFlush(entry);

        if (!entry.isBalanced()) {
            throw new UnbalancedJournalException(entry.getNumber(), entry.totalDebit(), entry.totalCredit());
        }
        return JournalResponse.from(entry);
    }

    @Transactional(readOnly = true)
    public JournalResponse get(Long id) {
        return JournalResponse.from(find(id));
    }

    @Transactional
    public JournalResponse approve(Long id, String user) {
        JournalEntry entry = find(id);
        try {
            entry.approve(user);
        } catch (IllegalStateException e) {
            throw new JournalStateException(e.getMessage());
        }
        return JournalResponse.from(entry);
    }

    private JournalEntry find(Long id) {
        return journals.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jurnal dengan id " + id + " tidak ditemukan"));
    }

    private Account activeAccount(String code) {
        Account account = accounts.findByCode(code)
                .orElseThrow(() -> new InvalidJournalException("Akun " + code + " tidak ditemukan"));
        if (!account.isActive()) {
            throw new InvalidJournalException("Akun " + code + " tidak aktif");
        }
        return account;
    }
}
