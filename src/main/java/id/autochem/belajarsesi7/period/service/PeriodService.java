package id.autochem.belajarsesi7.period.service;

import id.autochem.belajarsesi7.period.model.AccountingPeriod;
import id.autochem.belajarsesi7.period.repository.AccountingPeriodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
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
@Service
@RequiredArgsConstructor
public class PeriodService {

    private final AccountingPeriodRepository periods;

    /** Mengunci periode (idempotent: mengunci periode yang sudah terkunci tidak error). */
    @Transactional
    public void lock(YearMonth period, String user) {
        AccountingPeriod p = periods.findByPeriod(period.toString())
                .orElseGet(() -> periods.save(AccountingPeriod.open(period)));
        p.lock(user);
    }

    @Transactional(readOnly = true)
    public boolean isLocked(YearMonth period) {
        return periods.findByPeriod(period.toString()).map(AccountingPeriod::isLocked).orElse(false);
    }

    /** Dipanggil sebelum posting: menolak tanggal yang jatuh di periode terkunci. */
    @Transactional(readOnly = true)
    public void ensureOpen(LocalDate date) {
        YearMonth period = YearMonth.from(date);
        if (isLocked(period)) {
            throw new PeriodLockedException(period);
        }
    }
}
