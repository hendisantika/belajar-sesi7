package id.autochem.belajarsesi7.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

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
/** Halaman web sederhana (HTML statis + vanilla JS) yang memanggil REST API /api/v1. */
@Controller
public class WebPageController {

    @GetMapping({"/", "/accounts"})
    public String chartOfAccounts() {
        return "forward:/coa.html";
    }
}
