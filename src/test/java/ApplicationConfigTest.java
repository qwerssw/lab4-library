import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import config.ApplicationConfig;

public class ApplicationConfigTest {

    private Properties validProps() {
        Properties p = new Properties();
        p.setProperty("app.environment", "dev");
        p.setProperty("library.max.books.per.reader", "5");
        p.setProperty("library.loan.duration.days", "3");
        return p;
    }

    @Test
    public void testValidConfigLoads() {
        ApplicationConfig cfg = ApplicationConfig.fromProperties(validProps());
        assertEquals("dev", cfg.getEnvironment());
        assertEquals(5, cfg.getMaxBooksPerReader());
        assertEquals(3, cfg.getLoanDurationDays());
    }

    @Test
    public void testMissingEnvironmentFails() {
        Properties p = validProps();
        p.remove("app.environment");
        assertThrows(IllegalStateException.class,
                () -> ApplicationConfig.fromProperties(p));
    }

    @Test
    public void testNonNumericLimitFails() {
        Properties p = validProps();
        p.setProperty("library.max.books.per.reader", "abc");
        assertThrows(IllegalArgumentException.class,
                () -> ApplicationConfig.fromProperties(p));
    }

    @Test
    public void testNegativeLoanDaysFails() {
        Properties p = validProps();
        p.setProperty("library.loan.duration.days", "-5");
        assertThrows(IllegalStateException.class,
                () -> ApplicationConfig.fromProperties(p));
    }

    @Test
    public void testUnknownEnvironmentFails() {
        Properties p = validProps();
        p.setProperty("app.environment", "prod");
        assertThrows(IllegalStateException.class,
                () -> ApplicationConfig.fromProperties(p));
    }

    @Test
    public void testMissingFileFails() {
        assertThrows(IllegalArgumentException.class,
                () -> ApplicationConfig.load("config/does-not-exist.properties"));
    }
}