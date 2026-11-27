package id.autochem.belajarsesi7.e2e.api;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.Playwright;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;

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
public class PlaywrightApiHooks {

    @LocalServerPort int port;                                // aplikasi dari @SpringBootTest
    @Autowired ApiWorld world;

    @Before("@api-pw")
    public void openApi() {
        // Hanya APIRequestContext yang dipakai, jadi unduhan browser dilewati
        Playwright playwright = Playwright.create(new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
        world.open(playwright, playwright.request().newContext(
                new APIRequest.NewContextOptions().setBaseURL("http://localhost:" + port + "/")));
    }

    @After("@api-pw")
    public void closeApi() {
        world.api().dispose();
        world.playwright().close();
    }
}
