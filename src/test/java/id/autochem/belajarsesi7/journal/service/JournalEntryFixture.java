package id.autochem.belajarsesi7.journal.service;

import id.autochem.belajarsesi7.coa.model.Account;
import id.autochem.belajarsesi7.coa.model.AccountType;
import id.autochem.belajarsesi7.journal.model.JournalEntry;
import id.autochem.belajarsesi7.journal.model.JournalLine;

import java.math.BigDecimal;
import java.time.LocalDate;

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
/** Builder data uji: approvedEntry().debit("1101", "100000").credit("4101", "100000").build() */
final class JournalEntryFixture {

    private final JournalEntry entry;
    private final boolean approved;

    private JournalEntryFixture(boolean approved) {
        this.entry = JournalEntry.draft("JV-T", LocalDate.now());
        this.approved = approved;
    }

    static JournalEntryFixture approvedEntry() {
        return new JournalEntryFixture(true);
    }

    static JournalEntryFixture draftEntry() {
        return new JournalEntryFixture(false);
    }

    JournalEntryFixture debit(String code, String amount) {
        entry.addLine(new JournalLine(account(code), new BigDecimal(amount), BigDecimal.ZERO));
        return this;
    }

    JournalEntryFixture credit(String code, String amount) {
        entry.addLine(new JournalLine(account(code), BigDecimal.ZERO, new BigDecimal(amount)));
        return this;
    }

    JournalEntry build() {
        if (approved) {
            entry.approve("supervisor");
        }
        return entry;
    }

    private static Account account(String code) {
        AccountType type = switch (code.charAt(0)) {
            case '1' -> AccountType.ASSET;
            case '2' -> AccountType.LIABILITY;
            case '3' -> AccountType.EQUITY;
            case '4' -> AccountType.REVENUE;
            default -> AccountType.EXPENSE;
        };
        return Account.of(code, "Akun " + code, type);
    }
}
