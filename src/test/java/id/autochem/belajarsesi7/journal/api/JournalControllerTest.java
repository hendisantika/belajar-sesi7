package id.autochem.belajarsesi7.journal.api;

import id.autochem.belajarsesi7.common.error.ResourceNotFoundException;
import id.autochem.belajarsesi7.journal.model.JournalStatus;
import id.autochem.belajarsesi7.journal.service.InvalidJournalException;
import id.autochem.belajarsesi7.journal.service.JournalService;
import id.autochem.belajarsesi7.journal.service.JournalStateException;
import id.autochem.belajarsesi7.journal.service.PostingService;
import id.autochem.belajarsesi7.journal.service.UnbalancedJournalException;
import id.autochem.belajarsesi7.period.service.PeriodLockedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
@WebMvcTest(JournalController.class)
class JournalControllerTest {

    private static final String VALID_BODY = """
            {
              "number": "JV-001",
              "date": "2026-11-20",
              "description": "Penjualan tunai",
              "lines": [
                { "accountCode": "1101", "debit": 500000, "credit": 0 },
                { "accountCode": "4101", "debit": 0, "credit": 500000 }
              ]
            }""";

    @Autowired MockMvc mvc;
    @MockitoBean JournalService journals;
    @MockitoBean PostingService posting;

    private static JournalResponse response(long id, JournalStatus status) {
        return new JournalResponse(id, "JV-001", LocalDate.of(2026, 11, 20), "Penjualan tunai", status,
                new BigDecimal("500000"), new BigDecimal("500000"), List.of());
    }

    @Test
    void create_valid_menghasilkan_201_dan_location() throws Exception {
        when(journals.create(any())).thenReturn(response(5L, JournalStatus.DRAFT));

        mvc.perform(post("/api/v1/journals").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/journals/5")))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void create_kurang_dari_dua_baris_menghasilkan_400() throws Exception {
        mvc.perform(post("/api/v1/journals").contentType(MediaType.APPLICATION_JSON).content("""
                        { "number": "JV-001", "date": "2026-11-20",
                          "lines": [ { "accountCode": "1101", "debit": 1, "credit": 0 } ] }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors", hasItem(containsString("minimal 2 baris"))));
        verify(journals, never()).create(any());
    }

    @Test
    void body_json_rusak_menghasilkan_400() throws Exception {
        mvc.perform(post("/api/v1/journals").contentType(MediaType.APPLICATION_JSON).content("{ rusak"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Body request tidak dapat dibaca"))
                .andExpect(jsonPath("$.errors[0]").value(containsString("JSON")));
    }

    @Test
    void jurnal_tidak_seimbang_menghasilkan_400_dari_business_rule() throws Exception {
        when(journals.create(any())).thenThrow(new UnbalancedJournalException("JV-001",
                new BigDecimal("500000"), new BigDecimal("400000")));

        mvc.perform(post("/api/v1/journals").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("tidak seimbang")));
    }

    @Test
    void get_jurnal_tidak_ada_menghasilkan_404() throws Exception {
        when(journals.get(99L)).thenThrow(new ResourceNotFoundException("Jurnal dengan id 99 tidak ditemukan"));

        mvc.perform(get("/api/v1/journals/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(containsString("99")));
    }

    @Test
    void get_jurnal() throws Exception {
        when(journals.get(5L)).thenReturn(response(5L, JournalStatus.DRAFT));

        mvc.perform(get("/api/v1/journals/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value("JV-001"));
    }

    @Test
    void approve_memakai_header_x_user_default_supervisor() throws Exception {
        when(journals.approve(5L, "supervisor")).thenReturn(response(5L, JournalStatus.APPROVED));

        mvc.perform(post("/api/v1/journals/5/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void approve_jurnal_bukan_draft_menghasilkan_409() throws Exception {
        when(journals.approve(5L, "budi")).thenThrow(new JournalStateException("Hanya jurnal DRAFT yang dapat di-approve"));

        mvc.perform(post("/api/v1/journals/5/approve").header("X-User", "budi"))
                .andExpect(status().isConflict());
    }

    @Test
    void post_meneruskan_idempotency_key_dan_user() throws Exception {
        when(posting.post(5L, "budi", "key-1")).thenReturn(response(5L, JournalStatus.POSTED));

        mvc.perform(post("/api/v1/journals/5/post").header("Idempotency-Key", "key-1").header("X-User", "budi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("POSTED"));
    }

    @Test
    void post_tanpa_header_memakai_user_default_dan_tanpa_key() throws Exception {
        when(posting.post(5L, "accountant", null)).thenReturn(response(5L, JournalStatus.POSTED));

        mvc.perform(post("/api/v1/journals/5/post"))
                .andExpect(status().isOk());
        verify(posting).post(5L, "accountant", null);
    }

    @Test
    void akun_tidak_aktif_menghasilkan_400_dari_invalid_journal() throws Exception {
        when(journals.create(any())).thenThrow(new InvalidJournalException("Akun 1101 tidak aktif"));

        mvc.perform(post("/api/v1/journals").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Akun 1101 tidak aktif"));
    }

    @Test
    void posting_ke_periode_terkunci_menghasilkan_409() throws Exception {
        when(posting.post(5L, "accountant", null)).thenThrow(new PeriodLockedException(YearMonth.of(2026, 10)));

        mvc.perform(post("/api/v1/journals/5/post"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("2026-10")));
    }
}
