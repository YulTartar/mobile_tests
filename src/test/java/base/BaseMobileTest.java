package base;

import driver.DriverFactory;
import driver.MobileTestConfig;
import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;

import java.time.Duration;

public abstract class BaseMobileTest {
    protected AndroidDriver driver;

    protected void startDriver(String appPackage, String appActivity) {
        driver = DriverFactory.createDriver(appPackage, appActivity);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
    }

    protected int defaultTimeoutSeconds() {
        return MobileTestConfig.DEFAULT_TIMEOUT_SECONDS;
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
