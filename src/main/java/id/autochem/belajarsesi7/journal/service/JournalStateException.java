package id.autochem.belajarsesi7.journal.service;

import id.autochem.belajarsesi7.common.error.BusinessRuleException;
import org.springframework.http.HttpStatus;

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
public class JournalStateException extends BusinessRuleException {

    public JournalStateException(String message) {
        super(message);
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.CONFLICT;
    }
}
