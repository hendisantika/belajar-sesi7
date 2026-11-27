package id.autochem.belajarsesi7.coa.api;

import id.autochem.belajarsesi7.coa.model.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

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
public record CreateAccountRequest(
        @NotBlank @Size(max = 20) @Pattern(regexp = "\\d*", message = "harus berupa angka") String code,
        @NotBlank @Size(max = 100) String name,
        @NotNull AccountType type,
        @Size(max = 20) String parentCode) {
}
