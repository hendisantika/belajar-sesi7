package id.autochem.belajarsesi7.period.api;

import id.autochem.belajarsesi7.period.service.PeriodService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.YearMonth;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
@WebMvcTest(PeriodController.class)
class PeriodControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean PeriodService periods;

    @Test
    void lock_periode_dengan_user_default_admin() throws Exception {
        mvc.perform(post("/api/v1/periods/2026-10/lock"))
                .andExpect(status().isNoContent());
        verify(periods).lock(YearMonth.of(2026, 10), "admin");
    }

    @Test
    void lock_periode_dengan_header_x_user() throws Exception {
        mvc.perform(post("/api/v1/periods/2026-11/lock").header("X-User", "budi"))
                .andExpect(status().isNoContent());
        verify(periods).lock(YearMonth.of(2026, 11), "budi");
    }
}
