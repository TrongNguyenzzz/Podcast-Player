import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PodcastMessage POJO.
 */
public class PodcastMessageTest {

    @Test
    void testConstructorAndGetters() {
        PodcastMessage msg = new PodcastMessage("Episode 1", "play");
        assertEquals("Episode 1", msg.getEpisodeName());
        assertEquals("play", msg.getCommand());
    }

    @Test
    void testWithEmptyStrings() {
        PodcastMessage msg = new PodcastMessage("", "");
        assertEquals("", msg.getEpisodeName());
        assertEquals("", msg.getCommand());
    }

    @Test
    void testWithNullValues() {
        PodcastMessage msg = new PodcastMessage(null, null);
        assertNull(msg.getEpisodeName());
        assertNull(msg.getCommand());
    }

    @Test
    void testWithSpecialCharacters() {
        String specialName = "Episode #1 - \"Hello & Goodbye\" <test>";
        String specialCommand = "play/pause\tstop\nnext";
        PodcastMessage msg = new PodcastMessage(specialName, specialCommand);
        assertEquals(specialName, msg.getEpisodeName());
        assertEquals(specialCommand, msg.getCommand());
    }

    @Test
    void testWithUnicodeCharacters() {
        String unicodeName = "Episodio \u00e9pisode \u30a8\u30d4\u30bd\u30fc\u30c9";
        String unicodeCommand = "\u25b6\ufe0f";
        PodcastMessage msg = new PodcastMessage(unicodeName, unicodeCommand);
        assertEquals(unicodeName, msg.getEpisodeName());
        assertEquals(unicodeCommand, msg.getCommand());
    }

    @Test
    void testGetEpisodeNameReturnsCorrectValue() {
        PodcastMessage msg = new PodcastMessage("My Podcast Episode", "stop");
        assertEquals("My Podcast Episode", msg.getEpisodeName());
        assertNotEquals("stop", msg.getEpisodeName());
    }

    @Test
    void testGetCommandReturnsCorrectValue() {
        PodcastMessage msg = new PodcastMessage("My Podcast Episode", "stop");
        assertEquals("stop", msg.getCommand());
        assertNotEquals("My Podcast Episode", msg.getCommand());
    }
}
