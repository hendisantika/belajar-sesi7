package id.autochem.belajarsesi7.journal.api;

import id.autochem.belajarsesi7.journal.model.JournalEntry;
import id.autochem.belajarsesi7.journal.model.JournalStatus;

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
public record JournalResponse(Long id, String number, LocalDate date, String description, JournalStatus status,
                              BigDecimal totalDebit, BigDecimal totalCredit, List<Line> lines) {

    public record Line(String accountCode, String accountName, BigDecimal debit, BigDecimal credit) {
    }

    public static JournalResponse from(JournalEntry j) {
        List<Line> lines = j.getLines().stream()
                .map(l -> new Line(l.getAccount().getCode(), l.getAccount().getName(), l.getDebit(), l.getCredit()))
                .toList();
        return new JournalResponse(j.getId(), j.getNumber(), j.getDate(), j.getDescription(), j.getStatus(),
                j.totalDebit(), j.totalCredit(), lines);
    }
}
