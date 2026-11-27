package id.autochem.belajarsesi7.journal.api;

import id.autochem.belajarsesi7.journal.service.JournalService;
import id.autochem.belajarsesi7.journal.service.PostingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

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
@RequestMapping("/api/v1/journals")
@RequiredArgsConstructor
public class JournalController {

    private static final String DEFAULT_USER = "accountant";

    private final JournalService journals;
    private final PostingService posting;

    @PostMapping
    public ResponseEntity<JournalResponse> create(@Valid @RequestBody JournalRequest req) {
        JournalResponse created = journals.create(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public JournalResponse get(@PathVariable Long id) {
        return journals.get(id);
    }

    @PostMapping("/{id}/approve")
    public JournalResponse approve(@PathVariable Long id,
                                   @RequestHeader(name = "X-User", defaultValue = "supervisor") String user) {
        return journals.approve(id, user);
    }

    @PostMapping("/{id}/post")
    public JournalResponse post(@PathVariable Long id,
                                @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
                                @RequestHeader(name = "X-User", defaultValue = DEFAULT_USER) String user) {
        return posting.post(id, user, idempotencyKey);
    }
}
