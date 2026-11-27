package id.autochem.belajarsesi7.report.api;

import id.autochem.belajarsesi7.coa.model.AccountType;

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
public record TrialBalanceResponse(LocalDate asOf, List<Row> rows, BigDecimal totalDebit, BigDecimal totalCredit,
                                   boolean balanced) {

    public record Row(String accountCode, String accountName, AccountType type, BigDecimal debit,
                      BigDecimal credit, BigDecimal balance) {
    }
}
