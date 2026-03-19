package pages;

import driver.MobileTestConfig;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.MobileActions;

import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AlchemyPage {
    private static final String APP_PACKAGE = "com.ilyin.alchemy";
    private static final String APP_ACTIVITY = "com.ilyin.app_google_core.GoogleAppActivity";
    private static final int SCREEN_WIDTH = 1080;
    private static final int SCREEN_HEIGHT = 2400;
    private static final double AD_CLOSE_X = 1010d / 1080d;
    private static final double AD_CLOSE_Y = 106d / 2400d;
    private static final int PLAY_MIN_X = 280;
    private static final int PLAY_MAX_X = 810;
    private static final int PLAY_MIN_Y = 1340;
    private static final int PLAY_MAX_Y = 1560;
    private static final int HINTS_WIDGET_MIN_X = 90;
    private static final int HINTS_WIDGET_MAX_X = 430;
    private static final int HINTS_WIDGET_MIN_Y = 170;
    private static final int HINTS_WIDGET_MAX_Y = 330;
    private static final String PLAY = "\u0418\u0433\u0440\u0430\u0442\u044c";
    private static final String CONTINUE = "\u041f\u0440\u043e\u0434\u043e\u043b\u0436\u0438\u0442\u044c";
    private static final String ADD_HINTS = "\u0414\u043e\u0431\u0430\u0432\u043b\u0435\u043d\u0438\u0435 \u043f\u043e\u0434\u0441\u043a\u0430\u0437\u043e\u043a";
    private static final String HINTS = "\u041f\u043e\u0434\u0441\u043a\u0430\u0437\u043a\u0438";
    private static final String HINTS_PART = "\u043f\u043e\u0434\u0441\u043a\u0430\u0437";
    private static final String YOUR_HINTS = "Your hints";
    private static final String GET_HINTS = "Get hints";
    private static final String WATCH = "Watch";
    private static final String RECEIVE = "Receive";
    private static final String REWARD_COLLECTED = "REWARD COLLECTED";
    private static final String LEARN_MORE = "Learn more";
    private static final String WATCH_AD = "\u0440\u0435\u043a\u043b\u0430\u043c";
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d+)");

    private final AndroidDriver driver;
    private final int timeoutSeconds;

    public AlchemyPage(AndroidDriver driver, int timeoutSeconds) {
        this.driver = driver;
        this.timeoutSeconds = timeoutSeconds;
    }

    public static String appPackage() {
        return APP_PACKAGE;
    }

    public static String appActivity() {
        return APP_ACTIVITY;
    }

    public void tapPlayInMainMenu() {
        WebElement playButton = findMainMenuButton();
        if (playButton != null) {
            tapElementCenter(playButton);
            sleep(1500);
            return;
        }

        boolean tapped = MobileActions.tapFirstExisting(
                driver,
                3,
                MobileActions.byText(PLAY),
                AppiumBy.accessibilityId(PLAY),
                MobileActions.byTextContains(PLAY),
                MobileActions.byText("Play"),
                AppiumBy.accessibilityId("Play"),
                MobileActions.byTextContains("Play"),
                MobileActions.byText(CONTINUE),
                AppiumBy.accessibilityId(CONTINUE),
                MobileActions.byTextContains(CONTINUE)
        );

        if (!tapped) {
            MobileActions.tapByPercent(driver, 0.50, 0.61);
            sleep(1500);
        }
    }

    public void tapAddHints() {
        sleep(2000);
        WebElement hintsWidget = findHintsWidget();
        if (hintsWidget != null) {
            tapElementCenter(hintsWidget);
            sleep(2000);
        }

        if (!hintsScreenOpened()) {
            throw new IllegalStateException("Hints screen was not opened");
        }
    }

    public boolean hintsScreenOpened() {
        return MobileActions.isAnyVisible(
                driver,
                5,
                AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + HINTS_PART + "\")"),
                MobileActions.byText(YOUR_HINTS),
                MobileActions.byText(GET_HINTS),
                MobileActions.byText(WATCH)
        );
    }

    public int getHintsCount() {
        WebElement hintsWidget = findHintsWidget();
        if (hintsWidget != null) {
            int value = findNumberInside(hintsWidget.getRect(), 0, 10);
            if (value >= 0) {
                return value;
            }
        }

        int hintsCount = findCountNearHintsText();
        if (hintsCount >= 0) {
            return hintsCount;
        }

        List<WebElement> textViews = driver.findElements(AppiumBy.className("android.widget.TextView"));
        int bestCandidate = -1;
        for (WebElement textView : textViews) {
            String text = safeText(textView);
            if (text == null || text.isBlank()) {
                continue;
            }

            Matcher matcher = NUMBER_PATTERN.matcher(text);
            if (matcher.find()) {
                int value = Integer.parseInt(matcher.group(1));
                if (value >= 0 && value <= 10) {
                    bestCandidate = Math.max(bestCandidate, value);
                }
            }
        }
        return bestCandidate;
    }

    public void requestRewardForAd() {
        boolean tapped = MobileActions.tapFirstExisting(
                driver,
                timeoutSeconds,
                MobileActions.byTextContains(WATCH_AD),
                AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"" + WATCH_AD + "\")"),
                MobileActions.byText(WATCH),
                MobileActions.byTextContains(WATCH),
                AppiumBy.accessibilityId(WATCH)
        );

        if (!tapped) {
            throw new IllegalStateException("Button for rewarded ad was not found");
        }
    }

    public void waitForRewardAndReturn() {
        long deadline = System.currentTimeMillis() + MobileTestConfig.REWARDED_AD_TIMEOUT_SECONDS * 1000L;
        boolean adFlowHandled = false;
        while (System.currentTimeMillis() < deadline) {
            if (rewardWasCollected()) {
                if (!adFlowHandled) {
                    advanceRewardedAdFlow();
                    adFlowHandled = true;
                }
                closeAdOverlay();
                if (hintsScreenOpened()) {
                    return;
                }
            }

            if (tapAdCloseIfVisible()) {
                if (hintsScreenOpened()) {
                    return;
                }
            }

            if (hintsScreenOpened()) {
                return;
            }

            sleep(1000);
        }

        driver.navigate().back();
        driver.navigate().back();

        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .until(ignored -> hintsScreenOpened());
    }

    public void waitUntilHintsEqual(int expectedValue) {
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .until(ignored -> getHintsCount() == expectedValue);
    }

    private int findCountNearHintsText() {
        List<WebElement> textViews = driver.findElements(AppiumBy.className("android.widget.TextView"));
        for (WebElement textView : textViews) {
            String text = safeText(textView);
            if (text == null || !text.toLowerCase().contains(HINTS_PART)) {
                continue;
            }

            Matcher matcher = NUMBER_PATTERN.matcher(text);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
        }
        return -1;
    }

    private boolean tapAdCloseIfVisible() {
        boolean tapped = false;

        WebElement closeButton = findAdCloseButton();
        if (closeButton != null) {
            tapElementCenter(closeButton);
            tapped = true;
        } else {
            tapped = MobileActions.tapFirstExisting(
                    driver,
                    2,
                    AppiumBy.id("com.google.android.gms.ads:id/close_button"),
                    AppiumBy.id("com.google.android.gms.ads:id/rewarded_ad_activity_contextual_close"),
                    AppiumBy.accessibilityId("Close"),
                    AppiumBy.accessibilityId("\u0417\u0430\u043a\u0440\u044b\u0442\u044c"),
                    AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"close\")"),
                    AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Close\")")
            );
        }

        if (!tapped && rewardWasCollected()) {
            closeAdOverlay();
            tapped = true;
        }

        return tapped;
    }

    private boolean rewardWasCollected() {
        return MobileActions.isAnyVisible(
                driver,
                1,
                MobileActions.byText(REWARD_COLLECTED),
                MobileActions.byText(LEARN_MORE),
                MobileActions.byTextContains(LEARN_MORE)
        );
    }

    private void closeAdOverlay() {
        MobileActions.tapByPercent(driver, AD_CLOSE_X, AD_CLOSE_Y);
        sleep(1500);
        if (!hintsScreenOpened()) {
            driver.navigate().back();
            sleep(1000);
        }
    }

    private void advanceRewardedAdFlow() {
        for (int i = 0; i < 2; i++) {
            tapAdNextButton();
            sleep(1500);
            recoverFromExternalAdOpen();
            sleep(2000);
        }
    }

    private void tapAdNextButton() {
        long deadline = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < deadline) {
            WebElement nextButton = findAdNextButton();
            if (nextButton != null) {
                tapElementCenter(nextButton);
                return;
            }
            sleep(1000);
        }

        throw new IllegalStateException("Ad next button was not found");
    }

    private WebElement findAdNextButton() {
        for (WebElement imageView : driver.findElements(AppiumBy.className("android.widget.ImageView"))) {
            try {
                Rectangle rect = imageView.getRect();
                if (rect.x >= 900
                        && rect.y >= 150
                        && rect.y <= 320
                        && rect.width >= 100
                        && rect.height >= 100
                        && imageView.isDisplayed()
                        && imageView.isEnabled()) {
                    return imageView;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private WebElement findAdCloseButton() {
        for (WebElement imageView : driver.findElements(AppiumBy.className("android.widget.ImageView"))) {
            try {
                Rectangle rect = imageView.getRect();
                if (rect.x >= 900
                        && rect.y >= 130
                        && rect.y <= 280
                        && rect.width >= 120
                        && rect.height >= 100
                        && imageView.isDisplayed()
                        && imageView.isEnabled()) {
                    return imageView;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private WebElement findMainMenuButton() {
        for (WebElement view : driver.findElements(AppiumBy.className("android.view.View"))) {
            try {
                Rectangle rect = view.getRect();
                String text = safeText(view);
                if (rect.x >= PLAY_MIN_X
                        && rect.x <= PLAY_MAX_X
                        && rect.y >= PLAY_MIN_Y
                        && rect.y <= PLAY_MAX_Y
                        && rect.width >= 400
                        && rect.height >= 120
                        && "Play".equalsIgnoreCase(text)
                        && view.isDisplayed()
                        && view.isEnabled()) {
                    return view;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private WebElement findHintsWidget() {
        for (WebElement view : driver.findElements(AppiumBy.className("android.view.View"))) {
            try {
                Rectangle rect = view.getRect();
                if (rect.x >= HINTS_WIDGET_MIN_X
                        && rect.x <= HINTS_WIDGET_MAX_X
                        && rect.y >= HINTS_WIDGET_MIN_Y
                        && rect.y <= HINTS_WIDGET_MAX_Y
                        && rect.width >= 250
                        && rect.height >= 110
                        && view.isDisplayed()
                        && view.isEnabled()) {
                    return view;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private int findNumberInside(Rectangle area, int minValue, int maxValue) {
        for (WebElement textView : driver.findElements(AppiumBy.className("android.widget.TextView"))) {
            try {
                Rectangle rect = textView.getRect();
                if (!isInside(rect, area)) {
                    continue;
                }

                String text = safeText(textView);
                if (text == null || text.isBlank()) {
                    continue;
                }

                Matcher matcher = NUMBER_PATTERN.matcher(text);
                if (matcher.find()) {
                    int value = Integer.parseInt(matcher.group(1));
                    if (value >= minValue && value <= maxValue) {
                        return value;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return -1;
    }

    private boolean isInside(Rectangle rect, Rectangle area) {
        return rect.x >= area.x
                && rect.y >= area.y
                && rect.x + rect.width <= area.x + area.width
                && rect.y + rect.height <= area.y + area.height;
    }

    private void tapElementCenter(WebElement element) {
        Rectangle rect = element.getRect();
        int centerX = rect.x + rect.width / 2;
        int centerY = rect.y + rect.height / 2;
        MobileActions.tapByPercent(driver, centerX / (double) SCREEN_WIDTH, centerY / (double) SCREEN_HEIGHT);
    }

    private void recoverFromExternalAdOpen() {
        try {
            String currentPackage = driver.getCurrentPackage();
            if (currentPackage != null
                    && !currentPackage.isBlank()
                    && !APP_PACKAGE.equals(currentPackage)) {
                driver.navigate().back();
                sleep(1500);
            }
        } catch (Exception ignored) {
        }
    }

    private String safeText(WebElement element) {
        try {
            return element.getText();
        } catch (Exception e) {
            return "";
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Sleep interrupted", e);
        }
    }
}
