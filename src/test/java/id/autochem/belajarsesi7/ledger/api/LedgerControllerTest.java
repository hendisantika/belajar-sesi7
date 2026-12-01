package id.autochem.belajarsesi7.ledger.api;

import id.autochem.belajarsesi7.ledger.service.LedgerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Created by IntelliJ IDEA.
 * Project : belajar-sesi7
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 01/12/26
 * Time: 15.18
 */
@WebMvcTest(LedgerController.class)
class LedgerControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean LedgerService service;

    @Test
    void general_ledger_per_akun() throws Exception {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 30);
        when(service.generalLedger("1101", from, to)).thenReturn(new LedgerResponse("1101", "Kas", from, to,
                BigDecimal.ZERO,
                List.of(new LedgerResponse.Line(from, "JV-001", "Penjualan", new BigDecimal("500000"),
                        BigDecimal.ZERO, new BigDecimal("500000"))),
                new BigDecimal("500000")));

        mvc.perform(get("/api/v1/ledger/1101").param("from", "2026-11-01").param("to", "2026-11-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountCode").value("1101"))
                .andExpect(jsonPath("$.lines[0].journalNumber").value("JV-001"))
                .andExpect(jsonPath("$.closingBalance").value(500000));
    }
}
