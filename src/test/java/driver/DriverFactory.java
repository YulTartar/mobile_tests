package driver;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;

public final class DriverFactory {
    private DriverFactory() {
    }

    public static AndroidDriver createDriver(String appPackage, String appActivity) {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(MobileTestConfig.PLATFORM_NAME)
                .setAutomationName(MobileTestConfig.AUTOMATION_NAME)
                .setDeviceName(MobileTestConfig.DEVICE_NAME)
                .setNoReset(MobileTestConfig.NO_RESET)
                .setNewCommandTimeout(java.time.Duration.ofSeconds(120));

        if (!MobileTestConfig.PLATFORM_VERSION.isBlank()) {
            options.setPlatformVersion(MobileTestConfig.PLATFORM_VERSION);
        }

        if (!MobileTestConfig.UDID.isBlank()) {
            options.setUdid(MobileTestConfig.UDID);
        }

        if (appPackage != null && !appPackage.isBlank()) {
            options.setAppPackage(appPackage);
        }

        if (appActivity != null && !appActivity.isBlank()) {
            options.setAppActivity(appActivity);
        }

        try {
            return new AndroidDriver(URI.create(MobileTestConfig.APPIUM_URL).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid APPIUM_URL: " + MobileTestConfig.APPIUM_URL, e);
        }
    }
}
