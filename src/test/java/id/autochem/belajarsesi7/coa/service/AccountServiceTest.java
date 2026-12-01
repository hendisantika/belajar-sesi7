package id.autochem.belajarsesi7.coa.service;

import id.autochem.belajarsesi7.coa.api.AccountResponse;
import id.autochem.belajarsesi7.coa.api.CreateAccountRequest;
import id.autochem.belajarsesi7.coa.model.Account;
import id.autochem.belajarsesi7.coa.model.AccountType;
import id.autochem.belajarsesi7.coa.repository.AccountRepository;
import id.autochem.belajarsesi7.common.error.DuplicateResourceException;
import id.autochem.belajarsesi7.common.error.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock AccountRepository accounts;
    @InjectMocks AccountService service;

    @Test
    void kode_duplikat_ditolak() {
        when(accounts.existsByCode("1101")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateAccountRequest("1101", "Kas", AccountType.ASSET, null)))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("1101");
        verify(accounts, never()).save(any());
    }

    @Test
    void akun_induk_tidak_ditemukan_ditolak() {
        when(accounts.existsByCode("1105")).thenReturn(false);
        when(accounts.existsByCode("1100")).thenReturn(false);

        assertThatThrownBy(() -> service.create(new CreateAccountRequest("1105", "Kas Kecil", AccountType.ASSET, "1100")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("1100");
        verify(accounts, never()).save(any());
    }

    @Test
    void akun_dengan_induk_yang_ada_disimpan() {
        when(accounts.existsByCode("1105")).thenReturn(false);
        when(accounts.existsByCode("1100")).thenReturn(true);
        when(accounts.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        AccountResponse res = service.create(new CreateAccountRequest("1105", "Kas Kecil", AccountType.ASSET, "1100"));

        assertThat(res.code()).isEqualTo("1105");
        assertThat(res.parentCode()).isEqualTo("1100");
        assertThat(res.active()).isTrue();
    }

    @ParameterizedTest(name = "parentCode = \"{0}\" tidak dicek ke repository")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void akun_tanpa_induk_disimpan(String parentCode) {
        when(accounts.existsByCode("5101")).thenReturn(false);
        when(accounts.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        AccountResponse res = service.create(new CreateAccountRequest("5101", "Beban Gaji", AccountType.EXPENSE, parentCode));

        assertThat(res.type()).isEqualTo(AccountType.EXPENSE);
        verify(accounts, never()).existsByCode(parentCode);
    }

    @Test
    void get_mengembalikan_akun() {
        when(accounts.findById(1L)).thenReturn(Optional.of(Account.of("1101", "Kas", AccountType.ASSET)));

        assertThat(service.get(1L).name()).isEqualTo("Kas");
    }

    @Test
    void get_akun_tidak_ada_menghasilkan_not_found() {
        when(accounts.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void list_memetakan_halaman_ke_response() {
        Pageable pageable = PageRequest.of(0, 2);
        Page<Account> page = new PageImpl<>(List.of(
                Account.of("1101", "Kas", AccountType.ASSET),
                Account.of("2101", "Utang Usaha", AccountType.LIABILITY)), pageable, 5);
        when(accounts.findAll(pageable)).thenReturn(page);

        Page<AccountResponse> res = service.list(pageable);

        assertThat(res.getTotalElements()).isEqualTo(5);
        assertThat(res.getContent()).extracting(AccountResponse::code).containsExactly("1101", "2101");
    }

    @Test
    void deactivate_menonaktifkan_akun() {
        Account kas = Account.of("1101", "Kas", AccountType.ASSET);
        when(accounts.findById(1L)).thenReturn(Optional.of(kas));

        service.deactivate(1L);

        assertThat(kas.isActive()).isFalse();
    }
}
