package id.autochem.belajarsesi7.journal.service;

import id.autochem.belajarsesi7.common.error.BusinessRuleException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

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
public class UnbalancedJournalException extends BusinessRuleException {

    public UnbalancedJournalException(String number, BigDecimal debit, BigDecimal credit) {
        super("Jurnal " + number + " tidak seimbang: total debit " + debit.toPlainString()
                + " dan total kredit " + credit.toPlainString() + " harus sama dan lebih dari nol");
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.BAD_REQUEST;
    }
}
