package org.schabi.newpipe.extractor.services.youtube;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.schabi.newpipe.extractor.MediaFormat;

class YoutubeStreamUrlUtilsTest {

    @Test
    void testValidIpv4StreamUrl() {
        final String url = "https://rr1---sn-a5mlrn7z.googlevideo.com/videoplayback"
                + "?expire=1765840000&ei=abc123&ip=203.0.113.42&id=o-test&itag=140";
        assertEquals(1765840000L, YoutubeStreamUrlUtils.getExpiryTimestampSeconds(url));
        assertEquals("203.0.113.42", YoutubeStreamUrlUtils.getBoundIpAddress(url));
    }

    @Test
    void testValidIpv6StreamUrl() {
        final String url = "https://rr2---sn-example.googlevideo.com/videoplayback"
                + "?ip=2001%3Adb8%3A%3A1&expire=1765849999&itag=251";
        assertEquals(1765849999L, YoutubeStreamUrlUtils.getExpiryTimestampSeconds(url));
        assertEquals("2001%3Adb8%3A%3A1", YoutubeStreamUrlUtils.getBoundIpAddress(url));
    }

    @Test
    void testMissingOrMalformedParameters() {
        assertEquals(-1L, YoutubeStreamUrlUtils.getExpiryTimestampSeconds(null));
        assertEquals(-1L, YoutubeStreamUrlUtils.getExpiryTimestampSeconds(""));
        assertEquals(-1L, YoutubeStreamUrlUtils.getExpiryTimestampSeconds("not a valid url :// ["));
        assertEquals(-1L, YoutubeStreamUrlUtils.getExpiryTimestampSeconds(
                "https://example.com/videoplayback?expire=notanumber"));
        assertEquals(-1L, YoutubeStreamUrlUtils.getExpiryTimestampSeconds(
                "https://example.com/videoplayback?itag=140"));

        assertNull(YoutubeStreamUrlUtils.getBoundIpAddress(null));
        assertNull(YoutubeStreamUrlUtils.getBoundIpAddress(""));
        assertNull(YoutubeStreamUrlUtils.getBoundIpAddress("https://example.com/videoplayback"));
        assertTrue(YoutubeStreamUrlUtils.getQueryParameters("https://example.com/noquery")
                .isEmpty());
    }

    @Test
    void testItagItemCopyConstructorPreservesExpiryAndBoundIp() {
        final ItagItem original = new ItagItem(140, ItagItem.ItagType.AUDIO, MediaFormat.M4A, 128);
        original.setExpiryTimestampSeconds(1765840000L);
        original.setBoundIpAddress("203.0.113.42");

        final ItagItem copy = new ItagItem(original);
        assertEquals(1765840000L, copy.getExpiryTimestampSeconds());
        assertEquals("203.0.113.42", copy.getBoundIpAddress());
    }
}
