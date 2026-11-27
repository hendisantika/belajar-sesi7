package id.autochem.belajarsesi7.e2e.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/**
 * Created by IntelliJ IDEA.
 * Project : belajar-sesi7
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 27/11/26
 * Time: 20.46
 */
/** Page Object: detail UI halaman COA di satu tempat. */
public class CoaPage {

    private final Page page;

    public CoaPage(Page page) {
        this.page = page;
    }

    public CoaPage open() {
        page.navigate("/accounts");
        return this;
    }

    public void addAccount(String code, String name, String type) {
        button("Tambah akun").click();
        page.getByLabel("Kode akun").fill(code);
        page.getByLabel("Nama akun").fill(name);
        page.getByLabel("Tipe akun").selectOption(type);
        button("Simpan").click();
    }

    public Locator accountRows() {
        return page.getByRole(AriaRole.ROW);
    }

    public Locator errorAlert() {
        return page.getByRole(AriaRole.ALERT);
    }

    private Locator button(String name) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name));
    }
}
