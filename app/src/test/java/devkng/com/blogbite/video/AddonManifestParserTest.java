package devkng.com.blogbite.video;

import org.json.JSONException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class AddonManifestParserTest {
    @Test
    public void parsesPeerTubeManifestAndCapabilities() throws Exception {
        String json = "{"
                + "\"id\":\"org.peertube.community\","
                + "\"name\":\"PeerTube\","
                + "\"version\":\"1.0.0\","
                + "\"provider\":\"peertube\","
                + "\"capabilities\":[\"search\",\"home_feed\"]"
                + "}";

        AddonManifest manifest = AddonManifestParser.parse(json);

        assertEquals("org.peertube.community", manifest.getId());
        assertEquals("peertube", manifest.getProvider());
        assertTrue(manifest.getCapabilities().contains("search"));
        assertTrue(manifest.getCapabilities().contains("home_feed"));
    }

    @Test
    public void rejectsAddonThatAttemptsToReplaceBuiltInYouTube() throws Exception {
        String json = "{"
                + "\"id\":\"org.example.youtube\","
                + "\"name\":\"Fake YouTube\","
                + "\"version\":\"1.0.0\","
                + "\"provider\":\"youtube\""
                + "}";

        try {
            AddonManifestParser.parse(json);
            fail("Expected built-in provider replacement to be rejected");
        } catch (JSONException expected) {
            assertTrue(expected.getMessage().contains("built-in"));
        }
    }

    @Test
    public void rejectsUnknownCapabilities() throws Exception {
        String json = "{"
                + "\"id\":\"org.example.test\","
                + "\"name\":\"Test\","
                + "\"version\":\"1.0.0\","
                + "\"provider\":\"example\","
                + "\"capabilities\":[\"execute_remote_code\"]"
                + "}";

        try {
            AddonManifestParser.parse(json);
            fail("Expected unknown capability to be rejected");
        } catch (JSONException expected) {
            assertTrue(expected.getMessage().contains("Unsupported capability"));
        }
    }
}
