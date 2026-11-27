package id.autochem.belajarsesi7.coa.service;

import id.autochem.belajarsesi7.coa.api.AccountResponse;
import id.autochem.belajarsesi7.coa.api.CreateAccountRequest;
import id.autochem.belajarsesi7.coa.model.Account;
import id.autochem.belajarsesi7.coa.repository.AccountRepository;
import id.autochem.belajarsesi7.common.error.DuplicateResourceException;
import id.autochem.belajarsesi7.common.error.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accounts;

    @Transactional
    public AccountResponse create(CreateAccountRequest req) {
        if (accounts.existsByCode(req.code())) {
            throw new DuplicateResourceException("Akun dengan kode " + req.code() + " sudah ada");
        }
        if (req.parentCode() != null && !req.parentCode().isBlank() && !accounts.existsByCode(req.parentCode())) {
            throw new ResourceNotFoundException("Akun induk " + req.parentCode() + " tidak ditemukan");
        }
        Account saved = accounts.save(Account.of(req.code(), req.name(), req.type(), req.parentCode()));
        return AccountResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public AccountResponse get(Long id) {
        return AccountResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public Page<AccountResponse> list(Pageable pageable) {
        return accounts.findAll(pageable).map(AccountResponse::from);
    }

    @Transactional
    public void deactivate(Long id) {
        find(id).deactivate();
    }

    private Account find(Long id) {
        return accounts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Akun dengan id " + id + " tidak ditemukan"));
    }
}
