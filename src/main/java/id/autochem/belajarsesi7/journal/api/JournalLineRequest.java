package id.autochem.belajarsesi7.journal.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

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
public record JournalLineRequest(
        @NotBlank String accountCode,
        @NotNull @PositiveOrZero BigDecimal debit,
        @NotNull @PositiveOrZero BigDecimal credit) {
}
