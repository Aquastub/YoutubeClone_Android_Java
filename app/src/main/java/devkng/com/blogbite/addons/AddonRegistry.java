package devkng.com.blogbite.addons;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reads metadata-only addon manifests from assets/addons and persists enabled state.
 * Provider adapters must be registered by app code; manifests cannot install or run code.
 */
public final class AddonRegistry {
    private static final String PREFS = "video_addons";
    private static final String PREFIX = "enabled:";
    private final Context appContext;
    private final SharedPreferences preferences;
    private final List<AddonManifest> manifests = new ArrayList<>();

    public AddonRegistry(Context context) {
        appContext = context.getApplicationContext();
        preferences = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public synchronized List<AddonManifest> loadBundledManifests() throws IOException {
        manifests.clear();
        String[] files = appContext.getAssets().list("addons");
        if (files == null) return Collections.emptyList();

        for (String file : files) {
            if (!file.toLowerCase().endsWith(".json")) continue;
            try (InputStream input = appContext.getAssets().open("addons/" + file)) {
                String json = readFully(input);
                try {
                    AddonManifest manifest = AddonManifest.fromJson(json);
                    manifests.add(manifest);
                } catch (JSONException ignored) {
                    // Invalid manifests are skipped rather than partially trusted.
                }
            }
        }
        return Collections.unmodifiableList(new ArrayList<>(manifests));
    }

    public boolean isEnabled(String addonId) {
        return preferences.getBoolean(PREFIX + addonId, true);
    }

    public void setEnabled(String addonId, boolean enabled) {
        preferences.edit().putBoolean(PREFIX + addonId, enabled).apply();
    }

    public synchronized List<AddonManifest> getLoadedManifests() {
        return Collections.unmodifiableList(new ArrayList<>(manifests));
    }

    private static String readFully(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int count;
        while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }
}
