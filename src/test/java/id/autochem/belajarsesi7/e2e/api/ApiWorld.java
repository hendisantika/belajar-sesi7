package id.autochem.belajarsesi7.e2e.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;

import java.util.ArrayList;
import java.util.List;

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
/**
 * State per skenario (scope cucumber-glue, lihat BddTestConfiguration).
 * Bean ini di-inject sebagai scoped proxy, jadi state diakses lewat method (bukan field langsung).
 */
public class ApiWorld {
    private Playwright playwright;
    private APIRequestContext api;
    private final List<APIResponse> responses = new ArrayList<>();

    public Playwright playwright() {
        return playwright;
    }

    public APIRequestContext api() {
        return api;
    }

    public List<APIResponse> responses() {
        return responses;
    }

    public void open(Playwright playwright, APIRequestContext api) {
        this.playwright = playwright;
        this.api = api;
    }
}
