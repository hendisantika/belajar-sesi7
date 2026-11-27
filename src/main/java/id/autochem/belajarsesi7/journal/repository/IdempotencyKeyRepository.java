package id.autochem.belajarsesi7.journal.repository;

import id.autochem.belajarsesi7.journal.model.IdempotencyKey;
import org.springframework.data.jpa.repository.JpaRepository;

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
public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKey, String> {
}
