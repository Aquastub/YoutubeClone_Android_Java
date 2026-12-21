package devkng.com.blogbite.video;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** Validates declarative addon metadata. Parsing a manifest never loads code. */
public final class AddonManifestParser {
    private static final Pattern ID = Pattern.compile("[a-z][a-z0-9]*(\\.[a-z0-9-]+){1,5}");
    private static final Set<String> ALLOWED_CAPABILITIES;

    static {
        Set<String> values = new HashSet<>();
        Collections.addAll(values, "home_feed", "search", "channel_pages",
                "collections", "in_app_playback", "live_streams");
        ALLOWED_CAPABILITIES = Collections.unmodifiableSet(values);
    }

    private AddonManifestParser() { }

    public static AddonManifest parse(String json) throws JSONException {
        JSONObject object = new JSONObject(json);
        String id = required(object, "id");
        String name = required(object, "name");
        String version = required(object, "version");
        String provider = required(object, "provider");

        if (!ID.matcher(id).matches()) {
            throw new JSONException("Addon id must use reverse-DNS format.");
        }
        if (ProviderRegistry.CORE_YOUTUBE_ID.equals(provider)) {
            throw new JSONException("YouTube is built in and cannot be replaced by an addon.");
        }

        Set<String> capabilities = new HashSet<>();
        JSONArray array = object.optJSONArray("capabilities");
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                String capability = array.optString(i, "");
                if (!ALLOWED_CAPABILITIES.contains(capability)) {
                    throw new JSONException("Unsupported capability: " + capability);
                }
                capabilities.add(capability);
            }
        }

        return new AddonManifest(id, name, version,
                object.optString("description", ""), provider, capabilities,
                object.optString("homepage", ""), object.optString("privacyPolicy", ""));
    }

    private static String required(JSONObject object, String key) throws JSONException {
        String value = object.optString(key, "").trim();
        if (value.isEmpty()) throw new JSONException("Missing required field: " + key);
        return value;
    }
}
