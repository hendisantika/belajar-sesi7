package id.autochem.belajarsesi7.ledger.service;

import id.autochem.belajarsesi7.coa.model.Account;
import id.autochem.belajarsesi7.coa.repository.AccountRepository;
import id.autochem.belajarsesi7.common.error.ResourceNotFoundException;
import id.autochem.belajarsesi7.ledger.api.LedgerResponse;
import id.autochem.belajarsesi7.ledger.model.LedgerEntry;
import id.autochem.belajarsesi7.ledger.repository.LedgerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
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
@Service
@RequiredArgsConstructor
public class LedgerService {

    private final AccountRepository accounts;
    private final LedgerRepository ledger;

    @Transactional(readOnly = true)
    public LedgerResponse generalLedger(String code, LocalDate from, LocalDate to) {
        Account account = accounts.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Akun " + code + " tidak ditemukan"));
        boolean debitNormal = account.getType().isDebitNormal();

        BigDecimal opening = signed(debitNormal,
                ledger.sumDebitBefore(account.getId(), from), ledger.sumCreditBefore(account.getId(), from));
        BigDecimal running = opening;
        List<LedgerResponse.Line> lines = new ArrayList<>();
        for (LedgerEntry e : ledger.findLines(account.getId(), from, to)) {
            running = running.add(signed(debitNormal, e.getDebit(), e.getCredit()));
            lines.add(new LedgerResponse.Line(e.getDate(), e.getJournal().getNumber(), e.getDescription(),
                    e.getDebit(), e.getCredit(), running));
        }
        return new LedgerResponse(account.getCode(), account.getName(), from, to, opening, lines, running);
    }

    private static BigDecimal signed(boolean debitNormal, BigDecimal debit, BigDecimal credit) {
        return debitNormal ? debit.subtract(credit) : credit.subtract(debit);
    }
}
