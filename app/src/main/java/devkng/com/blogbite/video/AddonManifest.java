package devkng.com.blogbite.video;

import java.util.Collections;
import java.util.Set;

/** Metadata-only addon manifest. It never contains executable code. */
public final class AddonManifest {
    private final String id;
    private final String name;
    private final String version;
    private final String description;
    private final String provider;
    private final Set<String> capabilities;
    private final String homepage;
    private final String privacyPolicy;

    public AddonManifest(String id, String name, String version, String description,
                         String provider, Set<String> capabilities, String homepage,
                         String privacyPolicy) {
        this.id = id;
        this.name = name;
        this.version = version;
        this.description = description == null ? "" : description;
        this.provider = provider;
        this.capabilities = Collections.unmodifiableSet(capabilities);
        this.homepage = homepage == null ? "" : homepage;
        this.privacyPolicy = privacyPolicy == null ? "" : privacyPolicy;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getVersion() { return version; }
    public String getDescription() { return description; }
    public String getProvider() { return provider; }
    public Set<String> getCapabilities() { return capabilities; }
    public String getHomepage() { return homepage; }
    public String getPrivacyPolicy() { return privacyPolicy; }
}
