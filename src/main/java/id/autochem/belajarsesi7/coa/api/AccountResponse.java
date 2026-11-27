package id.autochem.belajarsesi7.coa.api;

import id.autochem.belajarsesi7.coa.model.Account;
import id.autochem.belajarsesi7.coa.model.AccountType;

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
public record AccountResponse(Long id, String code, String name, AccountType type, String parentCode,
                              boolean active) {

    public static AccountResponse from(Account a) {
        return new AccountResponse(a.getId(), a.getCode(), a.getName(), a.getType(), a.getParentCode(), a.isActive());
    }
}
