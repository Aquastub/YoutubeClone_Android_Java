package devkng.com.blogbite.video;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory registry for core providers and explicitly enabled addon adapters. */
public final class ProviderRegistry {
    public static final String CORE_YOUTUBE_ID = "youtube";

    private final Map<String, VideoProvider> providers = new LinkedHashMap<>();
    private final Map<String, Boolean> enabled = new LinkedHashMap<>();

    public synchronized void registerCoreProvider(VideoProvider provider) {
        register(provider, true);
    }

    public synchronized void registerAddonProvider(VideoProvider provider) {
        if (provider != null && CORE_YOUTUBE_ID.equals(provider.getId())) {
            throw new IllegalArgumentException("YouTube is a built-in provider, not an addon.");
        }
        register(provider, false);
    }

    private void register(VideoProvider provider, boolean enabledByDefault) {
        if (provider == null || provider.getId() == null || provider.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("A provider with a valid ID is required.");
        }
        String id = provider.getId().trim().toLowerCase(java.util.Locale.ROOT);
        if (!id.matches("[a-z0-9][a-z0-9._-]{1,63}")) {
            throw new IllegalArgumentException("Invalid provider ID: " + id);
        }
        if (providers.containsKey(id)) {
            throw new IllegalStateException("Provider already registered: " + id);
        }
        providers.put(id, provider);
        enabled.put(id, enabledByDefault);
    }

    public synchronized boolean setEnabled(String providerId, boolean isEnabled) {
        if (!providers.containsKey(providerId)) return false;
        if (CORE_YOUTUBE_ID.equals(providerId) && !isEnabled) {
            // Core YouTube can be hidden from feeds, but it is never uninstalled.
            enabled.put(providerId, false);
            return true;
        }
        enabled.put(providerId, isEnabled);
        return true;
    }

    public synchronized boolean isEnabled(String providerId) {
        Boolean value = enabled.get(providerId);
        return value != null && value;
    }

    public synchronized VideoProvider get(String providerId) {
        if (!isEnabled(providerId)) return null;
        return providers.get(providerId);
    }

    public synchronized List<VideoProvider> getEnabledProviders() {
        List<VideoProvider> result = new ArrayList<>();
        for (Map.Entry<String, VideoProvider> entry : providers.entrySet()) {
            if (isEnabled(entry.getKey())) result.add(entry.getValue());
        }
        return Collections.unmodifiableList(result);
    }

    public synchronized List<VideoProvider> getAllProviders() {
        return Collections.unmodifiableList(new ArrayList<>(providers.values()));
    }

    public synchronized boolean unregisterAddon(String providerId) {
        if (CORE_YOUTUBE_ID.equals(providerId)) return false;
        enabled.remove(providerId);
        return providers.remove(providerId) != null;
    }
}
