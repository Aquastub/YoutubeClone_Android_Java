package devkng.com.blogbite.video;

/** A provider-neutral video entry used by feeds, search and the player router. */
public final class VideoItem {
    private final String providerId;
    private final String id;
    private final String title;
    private final String description;
    private final String thumbnailUrl;
    private final String channelName;
    private final String duration;
    private final String watchUrl;

    public VideoItem(String providerId, String id, String title, String description,
                     String thumbnailUrl, String channelName, String duration, String watchUrl) {
        this.providerId = requireText(providerId, "providerId");
        this.id = requireText(id, "id");
        this.title = title == null ? "" : title;
        this.description = description == null ? "" : description;
        this.thumbnailUrl = thumbnailUrl == null ? "" : thumbnailUrl;
        this.channelName = channelName == null ? "" : channelName;
        this.duration = duration == null ? "" : duration;
        this.watchUrl = watchUrl == null ? "" : watchUrl;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
        return value.trim();
    }

    public String getProviderId() { return providerId; }
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public String getChannelName() { return channelName; }
    public String getDuration() { return duration; }
    public String getWatchUrl() { return watchUrl; }

    /** Provider-qualified identity prevents collisions between services. */
    public String getQualifiedId() { return providerId + ":" + id; }
}
