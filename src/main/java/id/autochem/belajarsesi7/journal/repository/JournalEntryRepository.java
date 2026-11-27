package id.autochem.belajarsesi7.journal.repository;

import id.autochem.belajarsesi7.journal.model.JournalEntry;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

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
public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {

    /** SELECT ... FOR UPDATE: dua request posting bersamaan diproses berurutan. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select j from JournalEntry j where j.id = :id")
    Optional<JournalEntry> findByIdForUpdate(Long id);

    Optional<JournalEntry> findByNumber(String number);

    boolean existsByNumber(String number);
}
