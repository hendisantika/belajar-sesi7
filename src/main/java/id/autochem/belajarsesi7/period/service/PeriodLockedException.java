package id.autochem.belajarsesi7.period.service;

import id.autochem.belajarsesi7.common.error.BusinessRuleException;
import org.springframework.http.HttpStatus;

import java.time.YearMonth;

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
public class PeriodLockedException extends BusinessRuleException {

    public PeriodLockedException(YearMonth period) {
        super("Periode " + period + " sudah dikunci, jurnal tidak dapat diposting");
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.CONFLICT;
    }
}
