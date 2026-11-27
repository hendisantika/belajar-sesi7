package id.autochem.belajarsesi7.bdd;

import id.autochem.belajarsesi7.e2e.UiWorld;
import id.autochem.belajarsesi7.e2e.api.ApiWorld;
import id.autochem.belajarsesi7.journal.repository.JournalEntryRepository;
import id.autochem.belajarsesi7.journal.service.JournalService;
import io.cucumber.spring.ScenarioScope;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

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
 * Bean khusus BDD. Didaftarkan lewat @TestConfiguration (bukan @Component) agar tidak ikut
 * ter-scan oleh Spring context test lain.
 */
@TestConfiguration(proxyBeanMethods = false)
public class BddTestConfiguration {

    @Bean
    TestDataFactory testDataFactory(JournalService journals, JournalEntryRepository entries) {
        return new TestDataFactory(journals, entries);
    }

    @Bean
    @ScenarioScope                                            // data per skenario
    ApiWorld apiWorld() {
        return new ApiWorld();
    }

    @Bean
    @ScenarioScope                                            // page & context browser per skenario
    UiWorld uiWorld() {
        return new UiWorld();
    }
}
