package devkng.com.blogbite.video;

import java.util.List;

/**
 * Adapter contract for a video service. Implementations must use that service's
 * documented/public interfaces and may return an external watch URL when the
 * service does not permit embedded playback.
 */
public interface VideoProvider {
    String getId();
    String getDisplayName();
    ProviderCapabilities getCapabilities();

    /** Search results. Return an empty list when no results are available. */
    List<VideoItem> search(String query, String pageToken) throws Exception;

    /** Returns a provider-approved URL for opening a video, or an empty string. */
    String getWatchUrl(VideoItem item);
}
