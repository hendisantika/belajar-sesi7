package id.autochem.belajarsesi7.report.service;

import id.autochem.belajarsesi7.coa.model.AccountType;
import id.autochem.belajarsesi7.ledger.repository.LedgerRepository;
import id.autochem.belajarsesi7.report.api.TrialBalanceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
@Service
@RequiredArgsConstructor
public class TrialBalanceService {

    private final LedgerRepository ledger;

    /**
     * Neraca saldo per tanggal: total mutasi debit & kredit tiap akun dari general ledger.
     * Karena setiap jurnal yang diposting seimbang, total debit selalu sama dengan total kredit.
     */
    @Transactional(readOnly = true)
    public TrialBalanceResponse trialBalance(LocalDate asOf) {
        List<TrialBalanceResponse.Row> rows = ledger.trialBalance(asOf).stream()
                .map(r -> {
                    AccountType type = (AccountType) r[2];
                    BigDecimal debit = (BigDecimal) r[3];
                    BigDecimal credit = (BigDecimal) r[4];
                    BigDecimal balance = type.isDebitNormal() ? debit.subtract(credit) : credit.subtract(debit);
                    return new TrialBalanceResponse.Row((String) r[0], (String) r[1], type, debit, credit, balance);
                })
                .toList();
        BigDecimal totalDebit = rows.stream().map(TrialBalanceResponse.Row::debit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredit = rows.stream().map(TrialBalanceResponse.Row::credit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new TrialBalanceResponse(asOf, rows, totalDebit, totalCredit, totalDebit.compareTo(totalCredit) == 0);
    }
}
