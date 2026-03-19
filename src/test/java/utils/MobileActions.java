package utils;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.regex.Pattern;

public final class MobileActions {
    private static final Pattern TIME_PATTERN = Pattern.compile("\\d{1,2}:\\d{2}");

    private MobileActions() {
    }

    public static WebElement waitVisible(AndroidDriver driver, By by, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public static boolean isVisible(AndroidDriver driver, By by, int timeoutSeconds) {
        try {
            waitVisible(driver, by, timeoutSeconds);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public static void tapCenter(AndroidDriver driver) {
        Dimension size = driver.manage().window().getSize();
        int x = size.width / 2;
        int y = size.height / 2;
        tap(driver, x, y);
    }

    public static void tapByPercent(AndroidDriver driver, double xPercent, double yPercent) {
        Dimension size = driver.manage().window().getSize();
        int x = (int) Math.round(size.width * xPercent);
        int y = (int) Math.round(size.height * yPercent);
        tap(driver, x, y);
    }

    private static void tap(AndroidDriver driver, int x, int y) {
        try {
            Map<String, Object> args = new HashMap<>();
            args.put("x", x);
            args.put("y", y);
            driver.executeScript("mobile: clickGesture", args);
            return;
        } catch (Exception ignored) {
        }

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(tap));
    }

    public static void hideKeyboardIfShown(AndroidDriver driver) {
        try {
            driver.hideKeyboard();
        } catch (Exception ignored) {
        }
    }

    public static void submit(AndroidDriver driver) {
        try {
            driver.executeScript("mobile: performEditorAction", Map.of("action", "search"));
        } catch (Exception ignored) {
            try {
                driver.pressKey(new KeyEvent(AndroidKey.SEARCH));
            } catch (Exception ignoredAgain) {
                try {
                    driver.pressKey(new KeyEvent(AndroidKey.ENTER));
                } catch (Exception ignoredOnceMore) {
                }
            }
        }
    }

    public static void swipeUp(AndroidDriver driver) {
        Dimension size = driver.manage().window().getSize();
        int centerX = size.width / 2;
        int startY = (int) (size.height * 0.8);
        int endY = (int) (size.height * 0.3);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(500), PointerInput.Origin.viewport(), centerX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
    }

    public static By byText(String text) {
        String safeText = text.replace("\\", "\\\\").replace("\"", "\\\"");
        return AppiumBy.androidUIAutomator(
                "new UiSelector().textMatches(\"(?i)" + safeText + "\")");
    }

    public static By byTextContains(String text) {
        String safeText = text.replace("\\", "\\\\").replace("\"", "\\\"");
        return AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + safeText + "\")");
    }

    public static boolean tapFirstExisting(AndroidDriver driver, int timeoutSeconds, By... locators) {
        for (By locator : locators) {
            if (isVisible(driver, locator, timeoutSeconds)) {
                driver.findElement(locator).click();
                return true;
            }
        }
        return false;
    }

    public static boolean isAnyVisible(AndroidDriver driver, int timeoutSeconds, By... locators) {
        for (By locator : locators) {
            if (isVisible(driver, locator, timeoutSeconds)) {
                return true;
            }
        }
        return false;
    }

    public static String firstVisibleTimeLabel(AndroidDriver driver) {
        List<WebElement> candidates = driver.findElements(AppiumBy.className("android.widget.TextView"));
        for (WebElement candidate : candidates) {
            try {
                String text = candidate.getText();
                if (text != null && TIME_PATTERN.matcher(text.trim()).matches()) {
                    return text.trim();
                }
            } catch (NoSuchElementException ignored) {
            }
        }
        return "";
    }

    public static List<String> visibleTimeLabels(AndroidDriver driver) {
        List<String> labels = new ArrayList<>();
        List<WebElement> candidates = driver.findElements(AppiumBy.className("android.widget.TextView"));
        for (WebElement candidate : candidates) {
            try {
                String text = candidate.getText();
                if (text != null) {
                    String normalized = text.trim();
                    if (TIME_PATTERN.matcher(normalized).matches()) {
                        labels.add(normalized);
                    }
                }
            } catch (NoSuchElementException ignored) {
            }
        }
        return labels;
    }
}
