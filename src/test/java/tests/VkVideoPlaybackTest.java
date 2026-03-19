package tests;

import base.BaseMobileTest;
import driver.MobileTestConfig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pages.VkVideoPage;
import pages.VkVideoPage.PlaybackResult;

public class VkVideoPlaybackTest extends BaseMobileTest {

    @Test
    void selectedVideoShouldStartPlayback() {
        startDriver(VkVideoPage.appPackage(), VkVideoPage.appActivity());

        VkVideoPage vkVideoPage = new VkVideoPage(driver, defaultTimeoutSeconds());
        vkVideoPage.closeStartupPopups();
        vkVideoPage.search(MobileTestConfig.VK_VIDEO_QUERY);
        vkVideoPage.openVideo(MobileTestConfig.VK_VIDEO_TITLE);

        PlaybackResult playbackResult = vkVideoPage.verifyPlayback();

        Assertions.assertTrue(
                playbackResult.playing(),
                "\u041d\u0435\u0433\u0430\u0442\u0438\u0432\u043d\u044b\u0439 \u0440\u0435\u0437\u0443\u043b\u044c\u0442\u0430\u0442: \u0432\u0438\u0434\u0435\u043e \u043d\u0435 \u0432\u043e\u0441\u043f\u0440\u043e\u0438\u0437\u0432\u043e\u0434\u0438\u0442\u0441\u044f. " + playbackResult.details()
        );
    }
}
