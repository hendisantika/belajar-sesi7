package id.autochem.belajarsesi7.period.api;

import id.autochem.belajarsesi7.period.service.PeriodService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
@RestController
@RequestMapping("/api/v1/periods")
@RequiredArgsConstructor
public class PeriodController {

    private final PeriodService periods;

    /** Mengunci periode, format {period} = yyyy-MM, contoh 2026-10. */
    @PostMapping("/{period}/lock")
    public ResponseEntity<Void> lock(@PathVariable YearMonth period,
                                     @RequestHeader(name = "X-User", defaultValue = "admin") String user) {
        periods.lock(period, user);
        return ResponseEntity.noContent().build();
    }
}
