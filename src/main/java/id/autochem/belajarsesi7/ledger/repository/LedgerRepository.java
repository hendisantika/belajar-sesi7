package id.autochem.belajarsesi7.ledger.repository;

import id.autochem.belajarsesi7.ledger.model.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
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
public interface LedgerRepository extends JpaRepository<LedgerEntry, Long> {

    long countByJournalId(Long journalId);

    @Query("""
            select e from LedgerEntry e join fetch e.journal
            where e.account.id = :accountId and e.date between :from and :to
            order by e.date, e.id""")
    List<LedgerEntry> findLines(Long accountId, LocalDate from, LocalDate to);

    @Query("""
            select coalesce(sum(e.debit), 0) from LedgerEntry e
            where e.account.id = :accountId and e.date < :before""")
    BigDecimal sumDebitBefore(Long accountId, LocalDate before);

    @Query("""
            select coalesce(sum(e.credit), 0) from LedgerEntry e
            where e.account.id = :accountId and e.date < :before""")
    BigDecimal sumCreditBefore(Long accountId, LocalDate before);

    /** Baris trial balance: [kode, nama, tipe, total debit, total kredit] per akun s.d. tanggal. */
    @Query("""
            select a.code, a.name, a.type, coalesce(sum(e.debit), 0), coalesce(sum(e.credit), 0)
            from LedgerEntry e join e.account a
            where e.date <= :asOf
            group by a.code, a.name, a.type
            order by a.code""")
    List<Object[]> trialBalance(LocalDate asOf);
}
