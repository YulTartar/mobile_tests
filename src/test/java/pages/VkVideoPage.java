package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.MobileActions;

import java.time.Duration;
import java.util.List;
import java.util.Set;

public class VkVideoPage {
    private static final String APP_PACKAGE = "com.vk.vkvideo";
    private static final String APP_ACTIVITY = "com.vk.video.screens.main.MainActivity";
    private static final String SEARCH = "\u041f\u043e\u0438\u0441\u043a";
    private static final String CONTINUE = "\u041f\u0440\u043e\u0434\u043e\u043b\u0436\u0438\u0442\u044c";
    private static final String UNDERSTOOD = "\u041f\u043e\u043d\u044f\u0442\u043d\u043e";
    private static final String ALLOW = "\u0420\u0430\u0437\u0440\u0435\u0448\u0438\u0442\u044c";
    private static final String NOT_NOW = "\u041d\u0435 \u0441\u0435\u0439\u0447\u0430\u0441";
    private static final String SKIP = "\u041f\u0440\u043e\u043f\u0443\u0441\u0442\u0438\u0442\u044c";
    private static final String CLOSE = "\u0417\u0430\u043a\u0440\u044b\u0442\u044c";
    private static final String PAUSE = "\u041f\u0430\u0443\u0437\u0430";
    private static final String PLAY = "\u0412\u043e\u0441\u043f\u0440\u043e\u0438\u0437\u0432\u0435\u0441\u0442\u0438";

    private final AndroidDriver driver;
    private final int timeoutSeconds;
    private String lastSearchQuery = "";

    public VkVideoPage(AndroidDriver driver, int timeoutSeconds) {
        this.driver = driver;
        this.timeoutSeconds = timeoutSeconds;
    }

    public static String appPackage() {
        return APP_PACKAGE;
    }

    public static String appActivity() {
        return APP_ACTIVITY;
    }

    public void closeStartupPopups() {
        List<String> dismissTexts = List.of(CONTINUE, UNDERSTOOD, ALLOW, NOT_NOW, SKIP, CLOSE);
        for (String text : dismissTexts) {
            MobileActions.tapFirstExisting(
                    driver,
                    2,
                    MobileActions.byText(text),
                    AppiumBy.accessibilityId(text)
            );
        }
    }

    public void search(String query) {
        lastSearchQuery = query == null ? "" : query.trim();
        MobileActions.tapFirstExisting(
                driver,
                timeoutSeconds,
                AppiumBy.accessibilityId(SEARCH),
                AppiumBy.accessibilityId("Search"),
                MobileActions.byText(SEARCH)
        );

        By searchField = AppiumBy.className("android.widget.EditText");
        var field = MobileActions.waitVisible(driver, searchField, timeoutSeconds);
        field.sendKeys(query);
        sleep(500);
        MobileActions.submit(driver);
        waitSearchResultsLoaded();
    }

    public void openVideo(String preferredTitle) {
        if (preferredTitle != null && !preferredTitle.isBlank()) {
            By exactTitle = resultItemByText(preferredTitle);
            if (MobileActions.isVisible(driver, exactTitle, 6)) {
                driver.findElement(exactTitle).click();
                return;
            }
        }

        if (!lastSearchQuery.isBlank()) {
            By queryResult = resultItemByText(lastSearchQuery);
            if (MobileActions.isVisible(driver, queryResult, 6)) {
                driver.findElement(queryResult).click();
                return;
            }
        }

        By firstResult = AppiumBy.androidUIAutomator(
                "new UiSelector().packageName(\"" + APP_PACKAGE + "\").classNameMatches(\".*TextView|.*ImageView\").clickable(true)");
        MobileActions.waitVisible(driver, firstResult, timeoutSeconds).click();
    }

    public PlaybackResult verifyPlayback() {
        waitPlayerLoaded();
        revealPlayerControls();

        if (isPauseControlVisible()) {
            return new PlaybackResult(true, "\u041f\u043b\u0435\u0435\u0440 \u043f\u043e\u043a\u0430\u0437\u0430\u043b \u043a\u043d\u043e\u043f\u043a\u0443 \u043f\u0430\u0443\u0437\u044b");
        }

        if (tapPlayControlIfVisible()) {
            sleep(2000);
            revealPlayerControls();
            if (isPauseControlVisible()) {
                return new PlaybackResult(true, "\u0412\u0438\u0434\u0435\u043e \u0437\u0430\u043f\u0443\u0449\u0435\u043d\u043e \u0447\u0435\u0440\u0435\u0437 \u043a\u043d\u043e\u043f\u043a\u0443 play");
            }
        }

        if (isPlayerSurfaceVisible()) {
            return new PlaybackResult(true, "\u041e\u0442\u043a\u0440\u044b\u0442 \u044d\u043a\u0440\u0430\u043d \u043f\u043b\u0435\u0435\u0440\u0430 \u0438 \u0432\u0438\u0434\u0435\u043e \u0432\u0438\u0434\u0438\u043c\u043e \u0432\u043e\u0441\u043f\u0440\u043e\u0438\u0437\u0432\u043e\u0434\u0438\u0442\u0441\u044f");
        }

        List<String> startTimes = MobileActions.visibleTimeLabels(driver);
        sleep(5000);
        revealPlayerControls();

        if (isPauseControlVisible()) {
            return new PlaybackResult(true, "\u041f\u043b\u0435\u0435\u0440 \u043f\u0435\u0440\u0435\u043a\u043b\u044e\u0447\u0438\u043b\u0441\u044f \u0432 \u0441\u043e\u0441\u0442\u043e\u044f\u043d\u0438\u0435 \u0432\u043e\u0441\u043f\u0440\u043e\u0438\u0437\u0432\u0435\u0434\u0435\u043d\u0438\u044f");
        }

        List<String> endTimes = MobileActions.visibleTimeLabels(driver);
        boolean progressed = hasPlaybackProgressed(startTimes, endTimes);
        if (progressed) {
            return new PlaybackResult(
                    true,
                    "\u0422\u0430\u0439\u043c\u0435\u0440 \u0432\u0438\u0434\u0435\u043e \u0438\u0437\u043c\u0435\u043d\u0438\u043b\u0441\u044f: " + startTimes + " -> " + endTimes
            );
        }

        return new PlaybackResult(
                false,
                "\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043f\u043e\u0434\u0442\u0432\u0435\u0440\u0434\u0438\u0442\u044c \u0432\u043e\u0441\u043f\u0440\u043e\u0438\u0437\u0432\u0435\u0434\u0435\u043d\u0438\u0435: \u043a\u043d\u043e\u043f\u043a\u0430 \u043f\u0430\u0443\u0437\u044b \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d\u0430, play \u043d\u0435 \u043f\u043e\u043c\u043e\u0433, \u0442\u0430\u0439\u043c\u0435\u0440\u044b " + startTimes + " -> " + endTimes
        );
    }

    private void waitPlayerLoaded() {
        By playerRoot = AppiumBy.androidUIAutomator("new UiSelector().packageName(\"" + APP_PACKAGE + "\")");
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.presenceOfElementLocated(playerRoot));
    }

    private boolean isPauseControlVisible() {
        return MobileActions.isAnyVisible(
                driver,
                2,
                AppiumBy.accessibilityId(PAUSE),
                AppiumBy.accessibilityId("Pause"),
                AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"" + PAUSE + "\")"),
                AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Pause\")")
        );
    }

    private boolean tapPlayControlIfVisible() {
        return MobileActions.tapFirstExisting(
                driver,
                2,
                AppiumBy.accessibilityId(PLAY),
                AppiumBy.accessibilityId("Play"),
                AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"" + PLAY + "\")"),
                AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Play\")"),
                MobileActions.byText(PLAY),
                MobileActions.byText("Play")
        );
    }

    private void revealPlayerControls() {
        MobileActions.tapCenter(driver);
        sleep(1000);
    }

    private boolean hasPlaybackProgressed(List<String> startTimes, List<String> endTimes) {
        if (startTimes.isEmpty() || endTimes.isEmpty()) {
            return false;
        }

        Set<String> startSet = Set.copyOf(startTimes);
        for (String endTime : endTimes) {
            if (!startSet.contains(endTime)) {
                return true;
            }
        }
        return false;
    }

    private boolean isPlayerSurfaceVisible() {
        return MobileActions.isAnyVisible(
                driver,
                2,
                AppiumBy.className("android.view.SurfaceView"),
                AppiumBy.className("android.view.TextureView")
        );
    }

    private void waitSearchResultsLoaded() {
        if (lastSearchQuery.isBlank()) {
            sleep(1500);
            return;
        }

        By queryResult = resultItemByText(lastSearchQuery);
        if (MobileActions.isVisible(driver, queryResult, 6)) {
            return;
        }

        sleep(2000);
    }

    private By resultItemByText(String text) {
        String safeText = text.replace("\\", "\\\\").replace("\"", "\\\"");
        return AppiumBy.androidUIAutomator(
                "new UiSelector().packageName(\"" + APP_PACKAGE + "\")" +
                        ".classNameMatches(\".*TextView|.*ImageView\")" +
                        ".textContains(\"" + safeText + "\")"
        );
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Sleep interrupted", e);
        }
    }

    public record PlaybackResult(boolean playing, String details) {
    }
}
