package id.autochem.belajarsesi7.period.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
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
@Entity
@Table(name = "accounting_period")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountingPeriod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 7)
    private String period;

    @Column(nullable = false)
    private boolean locked;

    @Column(name = "locked_by", length = 50)
    private String lockedBy;

    @Column(name = "locked_at")
    private Instant lockedAt;

    public static AccountingPeriod open(YearMonth period) {
        AccountingPeriod p = new AccountingPeriod();
        p.period = period.toString();
        return p;
    }

    public void lock(String user) {
        if (locked) {
            return;
        }
        this.locked = true;
        this.lockedBy = user;
        this.lockedAt = Instant.now();
    }
}
