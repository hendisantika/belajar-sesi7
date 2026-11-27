package id.autochem.belajarsesi7.coa.model;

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
public enum AccountType {
    ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE;

    /** Saldo normal debit untuk aset & beban, kredit untuk sisanya. */
    public boolean isDebitNormal() {
        return this == ASSET || this == EXPENSE;
    }
}
