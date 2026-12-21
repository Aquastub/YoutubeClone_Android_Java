package devkng.com.blogbite.video;

import java.util.Collections;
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

    /** Optional feed. Providers without this capability return an empty list. */
    default List<VideoItem> getHomeFeed(String pageToken) throws Exception {
        return Collections.emptyList();
    }

    /** Optional channel/creator listing. */
    default List<VideoItem> getChannelVideos(String channelId, String pageToken) throws Exception {
        return Collections.emptyList();
    }

    /** Optional collection or playlist listing. */
    default List<VideoItem> getCollectionVideos(String collectionId, String pageToken) throws Exception {
        return Collections.emptyList();
    }

    /** Returns a provider-approved URL for opening a video, or an empty string. */
    String getWatchUrl(VideoItem item);
}
