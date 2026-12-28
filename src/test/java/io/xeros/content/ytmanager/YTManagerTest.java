package io.xeros.content.ytmanager;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class YTManagerTest {
    @Test
    public void normalizesVideoIdsAndUrls() {
        assertEquals("_DrNFrrr_vk", YTManager.normalizeVideoId("_DrNFrrr_vk"));
        assertEquals("_DrNFrrr_vk", YTManager.normalizeVideoId("https://www.youtube.com/watch?v=_DrNFrrr_vk"));
        assertEquals("_DrNFrrr_vk", YTManager.normalizeVideoId("https://youtu.be/_DrNFrrr_vk?t=30"));
    }

    @Test
    public void rejectsInvalidVideoInput() {
        assertNull(YTManager.normalizeVideoId(null));
        assertNull(YTManager.normalizeVideoId("not a video id"));
    }
}
