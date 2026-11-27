package id.autochem.belajarsesi7.e2e;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;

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
/**
 * Satu instance per skenario Cucumber (scope cucumber-glue, lihat BddTestConfiguration).
 * Di-inject sebagai scoped proxy, jadi state diakses lewat method.
 */
public class UiWorld {
    private BrowserContext context;
    private Page page;

    public BrowserContext context() {
        return context;
    }

    public Page page() {
        return page;
    }

    public void open(BrowserContext context, Page page) {
        this.context = context;
        this.page = page;
    }
}
