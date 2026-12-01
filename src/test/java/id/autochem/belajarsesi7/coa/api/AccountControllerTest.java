package id.autochem.belajarsesi7.coa.api;

import id.autochem.belajarsesi7.coa.model.AccountType;
import id.autochem.belajarsesi7.coa.service.AccountService;
import id.autochem.belajarsesi7.common.error.DuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
 * Date: 27/11/26
 * Time: 20.33
 */
@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean AccountService service;     // Spring Boot 3.4+

    @Test
    void payload_tidak_valid_menghasilkan_400() throws Exception {
        mvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "", "name": "Kas", "type": "ASSET" }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value(containsString("code")));
        verify(service, never()).create(any());
    }

    @Test
    void create_valid_menghasilkan_201_dan_location() throws Exception {
        when(service.create(any())).thenReturn(new AccountResponse(7L, "1301", "Persediaan", AccountType.ASSET, null, true));

        mvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "1301", "name": "Persediaan", "type": "ASSET" }"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/accounts/7")))
                .andExpect(jsonPath("$.code").value("1301"));
    }

    @Test
    void kode_duplikat_menghasilkan_409_problem_detail() throws Exception {
        when(service.create(any())).thenThrow(new DuplicateResourceException("Akun dengan kode 1101 sudah ada"));

        mvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "1101", "name": "Kas", "type": "ASSET" }"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("1101")));
    }

    @Test
    void get_akun() throws Exception {
        when(service.get(7L)).thenReturn(new AccountResponse(7L, "1301", "Persediaan", AccountType.ASSET, null, true));

        mvc.perform(get("/api/v1/accounts/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Persediaan"));
    }

    @Test
    void list_akun_dengan_pagination() throws Exception {
        Pageable pageable = PageRequest.of(0, 1);
        when(service.list(any(Pageable.class))).thenReturn(new PageImpl<>(
                List.of(new AccountResponse(1L, "1101", "Kas", AccountType.ASSET, null, true)), pageable, 3));

        mvc.perform(get("/api/v1/accounts").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].code").value("1101"))
                .andExpect(jsonPath("$.page.totalElements").value(3));
    }

    @Test
    void deactivate_menghasilkan_204() throws Exception {
        mvc.perform(patch("/api/v1/accounts/7/deactivate"))
                .andExpect(status().isNoContent());
        verify(service).deactivate(eq(7L));
    }
}
