package id.autochem.belajarsesi7.e2e;

import com.microsoft.playwright.Locator;
import id.autochem.belajarsesi7.e2e.page.CoaPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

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
public class CoaUiSteps {

    @Autowired UiWorld world;
    private CoaPage coa;

    @Given("accountant membuka halaman Chart of Accounts")
    public void bukaHalaman() {
        coa = new CoaPage(world.page()).open();
    }

    @When("accountant menambah akun {string} dengan nama {string}")
    public void tambahAkun(String code, String name) {
        coa.addAccount(code, name, "ASSET");
    }

    @Then("akun {string} tampil di daftar akun")
    public void akunTampil(String text) {                     // auto-wait sampai muncul
        assertThat(coa.accountRows().filter(new Locator.FilterOptions().setHasText(text)))
                .hasCount(1);
    }

    @Then("muncul pesan error {string}")
    public void pesanError(String message) {
        assertThat(coa.errorAlert()).containsText(message);
    }
}
// assertThat = PlaywrightAssertions.assertThat (web-first assertion)
