package id.autochem.belajarsesi7.report.api;

import id.autochem.belajarsesi7.coa.model.AccountType;
import id.autochem.belajarsesi7.report.service.TrialBalanceService;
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
@WebMvcTest(ReportController.class)
class ReportControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean TrialBalanceService trialBalance;

    @Test
    void trial_balance_per_tanggal() throws Exception {
        LocalDate asOf = LocalDate.of(2026, 11, 30);
        BigDecimal amount = new BigDecimal("500000");
        when(trialBalance.trialBalance(asOf)).thenReturn(new TrialBalanceResponse(asOf,
                List.of(new TrialBalanceResponse.Row("1101", "Kas", AccountType.ASSET, amount, BigDecimal.ZERO, amount)),
                amount, amount, true));

        mvc.perform(get("/api/v1/reports/trial-balance").param("asOf", "2026-11-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows[0].accountCode").value("1101"))
                .andExpect(jsonPath("$.balanced").value(true));
    }

    @Test
    void tanpa_parameter_asOf_menghasilkan_400() throws Exception {
        mvc.perform(get("/api/v1/reports/trial-balance"))
                .andExpect(status().isBadRequest());
    }
}
