package org.schabi.newpipe.extractor.services.youtube;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;

/**
 * Helpers to inspect the {@code googlevideo.com} stream URLs returned by YouTube.
 *
 * <p>Those URLs are not plain, stateless links: they are signed (the {@code sig}/{@code lsig}
 * parameters cover the {@code sparams} set) and are bound to the conditions under which they were
 * minted. Two of those bindings matter to clients:
 *
 * <ul>
 *     <li><b>Expiry</b>: the {@code expire} parameter holds a Unix timestamp after which the URL
 *     is refused with HTTP 403.</li>
 *     <li><b>IP binding</b>: the {@code ip} parameter holds the IP address of the client that
 *     fetched the player response. If the client later uses a different IP (for example because
 *     the device switched from Wi-Fi to mobile data), the URL is refused with HTTP 403 as
 *     well.</li>
 * </ul>
 *
 * <p>Clients that cache stream URLs can use these helpers to tell a stale URL from a fresh one
 * and request a new one instead of retrying with a URL that will keep failing.
 */
public final class YoutubeStreamUrlUtils {

    /**
     * The query parameter holding the Unix timestamp (in seconds) at which the URL expires.
     */
    public static final String EXPIRE_PARAMETER = "expire";

    /**
     * The query parameter holding the IP address the URL is bound to.
     */
    public static final String IP_PARAMETER = "ip";

    private YoutubeStreamUrlUtils() {
        // no instances
    }

    /**
     * Extracts the query parameters of a URL.
     *
     * @param url the URL to parse
     * @return a map of the query parameters of the URL, or an empty map if the URL cannot be
     * parsed or has no query string
     */
    @Nonnull
    public static Map<String, String> getQueryParameters(@Nullable final String url) {
        final Map<String, String> parameters = new HashMap<>();
        if (url == null || url.isEmpty()) {
            return parameters;
        }

        final String query;
        try {
            query = new URI(url).getRawQuery();
        } catch (final URISyntaxException e) {
            return parameters;
        }
        if (query == null || query.isEmpty()) {
            return parameters;
        }

        for (final String pair : query.split("&")) {
            final int separatorIndex = pair.indexOf('=');
            if (separatorIndex <= 0) {
                continue;
            }
            final String name = pair.substring(0, separatorIndex);
            final String value = pair.substring(separatorIndex + 1);
            parameters.put(name, value);
        }

        return parameters;
    }

    /**
     * Gets the Unix timestamp (in seconds) at which the given stream URL expires.
     *
     * @param url a {@code googlevideo.com} stream URL
     * @return the expiry timestamp in seconds since the Unix epoch, or {@code -1} if the URL has
     * no usable {@code expire} parameter
     */
    public static long getExpiryTimestampSeconds(@Nullable final String url) {
        final String expire = getQueryParameters(url).get(EXPIRE_PARAMETER);
        if (expire == null) {
            return -1L;
        }
        try {
            return Long.parseLong(expire);
        } catch (final NumberFormatException e) {
            return -1L;
        }
    }

    /**
     * Gets the IP address the given stream URL is bound to.
     *
     * @param url a {@code googlevideo.com} stream URL
     * @return the IP address the URL is bound to, or {@code null} if the URL has no
     * {@code ip} parameter
     */
    @Nullable
    public static String getBoundIpAddress(@Nullable final String url) {
        return getQueryParameters(url).get(IP_PARAMETER);
    }
}
