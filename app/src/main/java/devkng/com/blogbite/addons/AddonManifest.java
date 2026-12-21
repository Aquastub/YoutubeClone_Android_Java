package devkng.com.blogbite.addons;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** Metadata-only addon manifest. It never contains executable code or download URLs for code. */
public final class AddonManifest {
    private static final Pattern ID_PATTERN =
            Pattern.compile("[a-z0-9]+([.-][a-z0-9]+)*");

    public final String id;
    public final String name;
    public final String version;
    public final String description;
    public final String providerId;
    public final String homepage;
    public final String privacyPolicy;
    public final Set<String> capabilities;

    private AddonManifest(String id, String name, String version, String description,
                          String providerId, String homepage, String privacyPolicy,
                          Set<String> capabilities) {
        this.id = id;
        this.name = name;
        this.version = version;
        this.description = description;
        this.providerId = providerId;
        this.homepage = homepage;
        this.privacyPolicy = privacyPolicy;
        this.capabilities = Collections.unmodifiableSet(capabilities);
    }

    public static AddonManifest fromJson(String json) throws JSONException {
        JSONObject object = new JSONObject(json);
        String id = required(object, "id");
        String name = required(object, "name");
        String version = required(object, "version");
        String providerId = required(object, "provider");

        if (!ID_PATTERN.matcher(id).matches() || !ID_PATTERN.matcher(providerId).matches()) {
            throw new JSONException("Addon and provider IDs must use lowercase reverse-DNS-style identifiers.");
        }

        Set<String> capabilities = new HashSet<>();
        JSONArray array = object.optJSONArray("capabilities");
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                String capability = array.optString(i, "").trim();
                if (!capability.isEmpty()) capabilities.add(capability);
            }
        }

        return new AddonManifest(id, name, version,
                object.optString("description", ""),
                providerId,
                safeWebUrl(object.optString("homepage", "")),
                safeWebUrl(object.optString("privacyPolicy", "")),
                capabilities);
    }

    private static String required(JSONObject object, String key) throws JSONException {
        String value = object.optString(key, "").trim();
        if (value.isEmpty()) throw new JSONException("Missing required field: " + key);
        return value;
    }

    private static String safeWebUrl(String value) {
        if (value == null || value.isEmpty()) return "";
        String lower = value.toLowerCase();
        return (lower.startsWith("https://") || lower.startsWith("http://")) ? value : "";
    }
}
