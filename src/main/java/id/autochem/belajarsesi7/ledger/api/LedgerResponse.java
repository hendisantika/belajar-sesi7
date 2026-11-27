package id.autochem.belajarsesi7.ledger.api;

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
public record LedgerResponse(String accountCode, String accountName, LocalDate from, LocalDate to,
                             BigDecimal openingBalance, List<Line> lines, BigDecimal closingBalance) {

    public record Line(LocalDate date, String journalNumber, String description, BigDecimal debit,
                       BigDecimal credit, BigDecimal balance) {
    }
}
