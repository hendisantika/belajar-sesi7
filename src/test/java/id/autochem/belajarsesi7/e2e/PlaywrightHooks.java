package id.autochem.belajarsesi7.e2e;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.nio.file.Paths;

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
public class PlaywrightHooks {

    private static Playwright playwright;
    private static Browser browser;

    @LocalServerPort int port;                                // aplikasi dari @SpringBootTest
    @Autowired UiWorld world;                                 // page & context per skenario

    /** Browser dibuka sekali saja, baru saat skenario @ui pertama (skenario API tidak butuh browser). */
    private static synchronized Browser browser() {
        if (browser == null) {
            playwright = Playwright.create();
            browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(!"true".equals(System.getenv("HEADED"))));
        }
        return browser;
    }

    @Before("@ui")                                            // browser context baru = sesi bersih
    public void newPage() {
        String baseUrl = System.getenv().getOrDefault("UI_BASE_URL", "http://localhost:" + port);
        BrowserContext context = browser().newContext(new Browser.NewContextOptions().setBaseURL(baseUrl));
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true).setSnapshots(true));
        world.open(context, context.newPage());
    }

    @After("@ui")
    public void closePage(Scenario scenario) {
        world.context().tracing().stop(new Tracing.StopOptions()
                .setPath(Paths.get("target/traces/" + scenario.getName().replaceAll("\\W+", "_") + ".zip")));
        world.context().close();
    }

    @AfterAll
    public static void closeBrowser() {
        if (browser != null) {
            browser.close();
            playwright.close();
        }
    }
}
