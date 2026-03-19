package driver;

public final class MobileTestConfig {
    public static final String APPIUM_URL = get("APPIUM_URL", "http://127.0.0.1:4723");
    public static final String PLATFORM_NAME = get("PLATFORM_NAME", "Android");
    public static final String PLATFORM_VERSION = get("PLATFORM_VERSION", "");
    public static final String DEVICE_NAME = get("DEVICE_NAME", "Android Emulator");
    public static final String AUTOMATION_NAME = get("AUTOMATION_NAME", "UiAutomator2");
    public static final String UDID = get("DEVICE_UDID", "");
    public static final String VK_VIDEO_QUERY = get("VK_VIDEO_QUERY", "\u041d\u043e\u0432\u043e\u0441\u0442\u0438");
    public static final String VK_VIDEO_TITLE = get("VK_VIDEO_TITLE", "");
    public static final int DEFAULT_TIMEOUT_SECONDS = Integer.parseInt(get("DEFAULT_TIMEOUT_SECONDS", "20"));
    public static final int REWARDED_AD_TIMEOUT_SECONDS = Integer.parseInt(get("REWARDED_AD_TIMEOUT_SECONDS", "35"));
    public static final boolean NO_RESET = Boolean.parseBoolean(get("NO_RESET", "false"));

    private MobileTestConfig() {
    }

    private static String get(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
