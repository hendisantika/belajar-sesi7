package id.autochem.belajarsesi7.period.service;

import id.autochem.belajarsesi7.period.model.AccountingPeriod;
import id.autochem.belajarsesi7.period.repository.AccountingPeriodRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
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
 * Time: 13.13
 */
@ExtendWith(MockitoExtension.class)
class PeriodServiceTest {

    private static final LocalDate TANGGAL = LocalDate.of(2026, 11, 15);
    private static final YearMonth PERIODE = YearMonth.of(2026, 11);

    @Mock AccountingPeriodRepository periods;

    // @Spy = objek ASLI yang dibungkus Mockito (partial mock):
    // semua method menjalankan kode asli, kecuali yang sengaja di-stub.
    // Digabung dengan @InjectMocks, mock repository disuntikkan lewat konstruktor.
    @Spy @InjectMocks PeriodService service;

    @Test
    void spy_menjalankan_kode_asli_jika_tidak_di_stub() {
        // repository (mock) bilang periode sudah dikunci
        AccountingPeriod locked = AccountingPeriod.open(PERIODE);
        locked.lock("supervisor");
        when(periods.findByPeriod("2026-11")).thenReturn(Optional.of(locked));

        // ensureOpen() & isLocked() asli berjalan -> exception asli dilempar
        assertThatThrownBy(() -> service.ensureOpen(TANGGAL))
                .isInstanceOf(PeriodLockedException.class);

        // spy juga bisa di-verify: panggilan INTERNAL ensureOpen() -> isLocked() ikut tercatat
        verify(service).isLocked(PERIODE);
    }

    @Test
    void spy_stub_sebagian_isLocked_true_maka_ensureOpen_menolak() {
        // Stub HANYA isLocked(); ensureOpen() tetap kode asli.
        // Pakai doReturn().when(spy), BUKAN when(spy.isLocked(..)):
        // when(spy.isLocked(..)) akan memanggil method asli dulu saat stubbing.
        doReturn(true).when(service).isLocked(PERIODE);

        assertThatThrownBy(() -> service.ensureOpen(TANGGAL))
                .isInstanceOf(PeriodLockedException.class)
                .hasMessageContaining("2026-11");

        // isLocked() di-stub, jadi repository tidak pernah disentuh
        verify(periods, never()).findByPeriod(anyString());
    }

    @Test
    void spy_stub_sebagian_isLocked_false_maka_ensureOpen_lolos() {
        doReturn(false).when(service).isLocked(PERIODE);

        assertThatCode(() -> service.ensureOpen(TANGGAL)).doesNotThrowAnyException();

        verify(service).isLocked(PERIODE);
        verify(periods, never()).findByPeriod(anyString());
    }
}
