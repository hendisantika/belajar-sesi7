package id.autochem.belajarsesi7.journal.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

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
public record JournalRequest(
        @NotBlank @Size(max = 30) String number,
        @NotNull LocalDate date,
        @Size(max = 255) String description,
        @NotNull @Size(min = 2, message = "minimal 2 baris") List<@Valid JournalLineRequest> lines) {
}
