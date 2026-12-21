package devkng.com.blogbite.video;

/** Explicit feature flags: providers only expose features they actually implement. */
public final class ProviderCapabilities {
    private final boolean homeFeed;
    private final boolean search;
    private final boolean channelPages;
    private final boolean collections;
    private final boolean inAppPlayback;
    private final boolean liveStreams;

    public ProviderCapabilities(boolean homeFeed, boolean search, boolean channelPages,
                                boolean collections, boolean inAppPlayback, boolean liveStreams) {
        this.homeFeed = homeFeed;
        this.search = search;
        this.channelPages = channelPages;
        this.collections = collections;
        this.inAppPlayback = inAppPlayback;
        this.liveStreams = liveStreams;
    }

    public boolean supportsHomeFeed() { return homeFeed; }
    public boolean supportsSearch() { return search; }
    public boolean supportsChannelPages() { return channelPages; }
    public boolean supportsCollections() { return collections; }
    public boolean supportsInAppPlayback() { return inAppPlayback; }
    public boolean supportsLiveStreams() { return liveStreams; }
}
