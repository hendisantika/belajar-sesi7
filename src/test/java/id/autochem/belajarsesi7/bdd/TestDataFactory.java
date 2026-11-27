package id.autochem.belajarsesi7.bdd;

import id.autochem.belajarsesi7.journal.api.JournalLineRequest;
import id.autochem.belajarsesi7.journal.api.JournalRequest;
import id.autochem.belajarsesi7.journal.model.JournalEntry;
import id.autochem.belajarsesi7.journal.repository.JournalEntryRepository;
import id.autochem.belajarsesi7.journal.service.JournalService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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
/** Helper data test: membuat jurnal APPROVED lewat service (bukan lewat HTTP). */
public class TestDataFactory {

    private final JournalService journals;
    private final JournalEntryRepository entries;

    public TestDataFactory(JournalService journals, JournalEntryRepository entries) {
        this.journals = journals;
        this.entries = entries;
    }

    /** Baris dari DataTable Gherkin dengan kolom: akun | debit | kredit. */
    public Long approvedJournal(String number, LocalDate date, List<Map<String, String>> rows) {
        List<JournalLineRequest> lines = rows.stream()
                .map(r -> new JournalLineRequest(r.get("akun"), new BigDecimal(r.get("debit")),
                        new BigDecimal(r.get("kredit"))))
                .toList();
        return approve(new JournalRequest(number, date, "Jurnal " + number, lines));
    }

    public Long approvedJournal(String number, LocalDate date, String debitCode, String creditCode,
                                BigDecimal amount) {
        return approve(new JournalRequest(number, date, "Jurnal " + number, List.of(
                new JournalLineRequest(debitCode, amount, BigDecimal.ZERO),
                new JournalLineRequest(creditCode, BigDecimal.ZERO, amount))));
    }

    public Long idOf(String number) {
        return entries.findByNumber(number).map(JournalEntry::getId)
                .orElseThrow(() -> new IllegalStateException("Jurnal " + number + " tidak ditemukan"));
    }

    private Long approve(JournalRequest request) {
        Long id = journals.create(request).id();
        journals.approve(id, "supervisor");
        return id;
    }
}
