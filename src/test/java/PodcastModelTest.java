import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PodcastModel. Uses reflection to inject mocked MediaPlayers
 * so that we avoid JavaFX toolkit initialization.
 */
@ExtendWith(MockitoExtension.class)
public class PodcastModelTest {

    private PodcastModel model;

    @Mock
    private MediaPlayer mockPlayer1;

    @Mock
    private MediaPlayer mockPlayer2;

    @Mock
    private MediaPlayer mockPlayer3;

    @BeforeEach
    void setUp() throws Exception {
        model = new PodcastModel();
    }

    /**
     * Helper to inject a value into a private field of PodcastModel.
     */
    private void setField(String fieldName, Object value) throws Exception {
        Field field = PodcastModel.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(model, value);
    }

    /**
     * Helper to get a value from a private field of PodcastModel.
     */
    private Object getField(String fieldName) throws Exception {
        Field field = PodcastModel.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(model);
    }

    // --- removeEpisode tests ---

    @Test
    void testRemoveEpisode_existingEpisode_returnsTrue() throws Exception {
        HashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        playlist.put("episode1", mockPlayer1);
        playlist.put("episode2", mockPlayer2);
        setField("episodePlaylist", playlist);

        assertTrue(model.removeEpisode("episode1"));
        assertFalse(model.getCollection().containsKey("episode1"));
    }

    @Test
    void testRemoveEpisode_nonExistingEpisode_returnsFalse() throws Exception {
        HashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        playlist.put("episode1", mockPlayer1);
        setField("episodePlaylist", playlist);

        assertFalse(model.removeEpisode("nonexistent"));
        assertTrue(model.getCollection().containsKey("episode1"));
    }

    @Test
    void testRemoveEpisode_emptyPlaylist_returnsFalse() throws Exception {
        HashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        setField("episodePlaylist", playlist);

        assertFalse(model.removeEpisode("episode1"));
    }

    // --- isEpisodePlaying tests ---

    @Test
    void testIsEpisodePlaying_nullCurrentEpisode_returnsFalse() {
        // currentEpisode is null by default
        assertFalse(model.isEpisodePlaying());
    }

    @Test
    void testIsEpisodePlaying_statusPlaying_returnsTrue() throws Exception {
        setField("currentEpisode", mockPlayer1);
        when(mockPlayer1.getStatus()).thenReturn(MediaPlayer.Status.PLAYING);

        assertTrue(model.isEpisodePlaying());
    }

    @Test
    void testIsEpisodePlaying_statusPaused_returnsFalse() throws Exception {
        setField("currentEpisode", mockPlayer1);
        when(mockPlayer1.getStatus()).thenReturn(MediaPlayer.Status.PAUSED);

        assertFalse(model.isEpisodePlaying());
    }

    @Test
    void testIsEpisodePlaying_statusStopped_returnsFalse() throws Exception {
        setField("currentEpisode", mockPlayer1);
        when(mockPlayer1.getStatus()).thenReturn(MediaPlayer.Status.STOPPED);

        assertFalse(model.isEpisodePlaying());
    }

    // --- getCurrentEpisode tests ---

    @Test
    void testGetCurrentEpisode_returnsCorrectName() throws Exception {
        setField("currentEpisodeName", "TestEpisode");
        assertEquals("TestEpisode", model.getCurrentEpisode());
    }

    @Test
    void testGetCurrentEpisode_initiallyNull() {
        assertNull(model.getCurrentEpisode());
    }

    // --- getCollection tests ---

    @Test
    void testGetCollection_returnsPlaylist() throws Exception {
        HashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        playlist.put("ep1", mockPlayer1);
        playlist.put("ep2", mockPlayer2);
        setField("episodePlaylist", playlist);

        assertEquals(playlist, model.getCollection());
        assertEquals(2, model.getCollection().size());
    }

    @Test
    void testGetCollection_emptyByDefault() {
        assertTrue(model.getCollection().isEmpty());
    }

    // --- getAllPodcasts tests ---

    @Test
    void testGetAllPodcasts_returnsCorrectMap() throws Exception {
        HashMap<String, HashMap<String, MediaPlayer>> allPodcasts = new HashMap<>();
        HashMap<String, MediaPlayer> podcast1 = new HashMap<>();
        podcast1.put("ep1", mockPlayer1);
        allPodcasts.put("Podcast A", podcast1);
        setField("allPodcasts", allPodcasts);

        assertEquals(allPodcasts, model.getAllPodcasts());
        assertEquals(1, model.getAllPodcasts().size());
    }

    @Test
    void testGetAllPodcasts_emptyByDefault() {
        assertTrue(model.getAllPodcasts().isEmpty());
    }

    // --- setRate tests ---

    @Test
    void testSetRate_updatesCurrentSpeed() throws Exception {
        model.setRate(2.0);
        double speed = (double) getField("currentSpeed");
        assertEquals(2.0, speed);
    }

    @Test
    void testSetRate_defaultSpeed() throws Exception {
        double speed = (double) getField("currentSpeed");
        assertEquals(1.0, speed);
    }

    @Test
    void testSetRate_variousSpeeds() throws Exception {
        model.setRate(0.5);
        assertEquals(0.5, (double) getField("currentSpeed"));

        model.setRate(4.0);
        assertEquals(4.0, (double) getField("currentSpeed"));

        model.setRate(8.0);
        assertEquals(8.0, (double) getField("currentSpeed"));
    }

    // --- skipEpisode tests ---

    @Test
    void testSkipEpisode_movesToNextEpisode() throws Exception {
        LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        playlist.put("ep1", mockPlayer1);
        playlist.put("ep2", mockPlayer2);
        playlist.put("ep3", mockPlayer3);
        setField("episodePlaylist", playlist);
        setField("currentEpisodeName", "ep1");
        setField("currentEpisode", mockPlayer1);

        model.skipEpisode();

        assertEquals("ep2", model.getCurrentEpisode());
        verify(mockPlayer1).stop();
    }

    @Test
    void testSkipEpisode_wrapsAroundAtEnd() throws Exception {
        LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        playlist.put("ep1", mockPlayer1);
        playlist.put("ep2", mockPlayer2);
        setField("episodePlaylist", playlist);
        setField("currentEpisodeName", "ep2");
        setField("currentEpisode", mockPlayer2);

        model.skipEpisode();

        assertEquals("ep1", model.getCurrentEpisode());
        verify(mockPlayer2).stop();
    }

    @Test
    void testSkipEpisode_emptyPlaylist_doesNothing() throws Exception {
        LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        setField("episodePlaylist", playlist);

        // Should not throw
        model.skipEpisode();
    }

    // --- previousEpisode tests ---

    @Test
    void testPreviousEpisode_movesToPreviousEpisode() throws Exception {
        LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        playlist.put("ep1", mockPlayer1);
        playlist.put("ep2", mockPlayer2);
        playlist.put("ep3", mockPlayer3);
        setField("episodePlaylist", playlist);
        setField("currentEpisodeName", "ep2");
        setField("currentEpisode", mockPlayer2);

        model.previousEpisode();

        assertEquals("ep1", model.getCurrentEpisode());
        verify(mockPlayer2).stop();
    }

    @Test
    void testPreviousEpisode_wrapsAroundAtBeginning() throws Exception {
        LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        playlist.put("ep1", mockPlayer1);
        playlist.put("ep2", mockPlayer2);
        playlist.put("ep3", mockPlayer3);
        setField("episodePlaylist", playlist);
        setField("currentEpisodeName", "ep1");
        setField("currentEpisode", mockPlayer1);

        model.previousEpisode();

        assertEquals("ep3", model.getCurrentEpisode());
        verify(mockPlayer1).stop();
    }

    @Test
    void testPreviousEpisode_emptyPlaylist_doesNothing() throws Exception {
        LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        setField("episodePlaylist", playlist);

        // Should not throw
        model.previousEpisode();
    }

    // --- shufflePodcast tests ---

    @Test
    void testShufflePodcast_trueShufflesPlaylist() throws Exception {
        // Use 5+ elements and run multiple trials to verify ordering actually changes.
        // With 5 elements, the probability that 10 consecutive shuffles all produce
        // the original order is (1/120)^10, effectively zero.
        MediaPlayer mockPlayer4 = mock(MediaPlayer.class);
        MediaPlayer mockPlayer5 = mock(MediaPlayer.class);

        List<String> originalOrder = Arrays.asList("ep1", "ep2", "ep3", "ep4", "ep5");
        boolean orderChanged = false;

        for (int trial = 0; trial < 10; trial++) {
            LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
            playlist.put("ep1", mockPlayer1);
            playlist.put("ep2", mockPlayer2);
            playlist.put("ep3", mockPlayer3);
            playlist.put("ep4", mockPlayer4);
            playlist.put("ep5", mockPlayer5);
            setField("episodePlaylist", playlist);

            model.shufflePodcast(true);

            HashMap<String, MediaPlayer> result = model.getCollection();
            // All elements must still be present
            assertEquals(5, result.size());
            assertTrue(result.containsKey("ep1"));
            assertTrue(result.containsKey("ep2"));
            assertTrue(result.containsKey("ep3"));
            assertTrue(result.containsKey("ep4"));
            assertTrue(result.containsKey("ep5"));

            // Check if the order differs from the original
            List<String> shuffledOrder = new ArrayList<>(result.keySet());
            if (!shuffledOrder.equals(originalOrder)) {
                orderChanged = true;
            }
        }

        assertTrue(orderChanged,
                "Shuffle should produce a different ordering in at least one of 10 trials with 5 elements");
    }

    @Test
    void testShufflePodcast_falseRestoresOriginal() throws Exception {
        LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        playlist.put("ep1", mockPlayer1);
        playlist.put("ep2", mockPlayer2);
        setField("episodePlaylist", playlist);

        LinkedHashMap<String, MediaPlayer> unshuffled = new LinkedHashMap<>();
        unshuffled.put("ep1", mockPlayer1);
        unshuffled.put("ep2", mockPlayer2);
        setField("unShuffledPlaylist", unshuffled);

        model.shufflePodcast(false);

        assertEquals(unshuffled, model.getCollection());
    }

    @Test
    void testShufflePodcast_emptyPlaylist_doesNothing() throws Exception {
        LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        setField("episodePlaylist", playlist);

        // Should not throw
        model.shufflePodcast(true);
        model.shufflePodcast(false);
    }

    // --- playEpisode tests ---

    @Test
    void testPlayEpisode_delegatesToMediaPlayer() throws Exception {
        LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        playlist.put("ep1", mockPlayer1);
        setField("episodePlaylist", playlist);
        setField("currentSpeed", 1.5);

        model.playEpisode("ep1");

        assertEquals("ep1", model.getCurrentEpisode());
        verify(mockPlayer1).play();
        verify(mockPlayer1).setRate(1.5);
    }

    // --- pauseEpisode tests ---

    @Test
    void testPauseEpisode_delegatesToMediaPlayer() throws Exception {
        setField("currentEpisode", mockPlayer1);
        setField("currentEpisodeName", "ep1");

        Duration mockDuration = Duration.seconds(30.0);
        when(mockPlayer1.getCurrentTime()).thenReturn(mockDuration);

        model.pauseEpisode();

        verify(mockPlayer1).pause();
        verify(mockPlayer1).setStartTime(Duration.seconds(30.0));
    }

    // --- stopEpisode tests ---

    @Test
    void testStopEpisode_delegatesToMediaPlayer() throws Exception {
        setField("currentEpisode", mockPlayer1);
        setField("currentEpisodeName", "ep1");

        model.stopEpisode();

        verify(mockPlayer1).stop();
    }

    // --- fastForward tests ---

    @Test
    void testFastForward_setsRateOnMediaPlayer() throws Exception {
        setField("currentEpisode", mockPlayer1);
        setField("currentEpisodeName", "ep1");

        model.fastForward(2.0);

        verify(mockPlayer1).setRate(2.0);
        assertEquals(2.0, (double) getField("currentSpeed"));
    }

    // --- repeatingEpisode tests ---

    @Test
    void testRepeatingEpisode_setsCycleCount() throws Exception {
        setField("currentEpisode", mockPlayer1);

        model.repeatingEpisode();

        verify(mockPlayer1).setCycleCount((int) Math.round(Duration.INDEFINITE.toSeconds()));
    }

    @Test
    void testRepeatingEpisode_nullCurrentEpisode_doesNothing() {
        // currentEpisode is null by default, should not throw
        model.repeatingEpisode();
    }

    // --- skipOrRewind tests ---

    @Test
    void testSkipOrRewind_seeksCorrectPosition() throws Exception {
        setField("currentEpisode", mockPlayer1);
        Duration currentTime = Duration.seconds(10.0);
        when(mockPlayer1.getCurrentTime()).thenReturn(currentTime);

        model.skipOrRewind(5.0);

        verify(mockPlayer1).seek(Duration.seconds(15.0));
    }

    @Test
    void testSkipOrRewind_negativeAmount_rewinds() throws Exception {
        setField("currentEpisode", mockPlayer1);
        Duration currentTime = Duration.seconds(20.0);
        when(mockPlayer1.getCurrentTime()).thenReturn(currentTime);

        model.skipOrRewind(-5.0);

        verify(mockPlayer1).seek(Duration.seconds(15.0));
    }

    @Test
    void testSkipOrRewind_rewindPastStart_seeksNegativeDuration() throws Exception {
        // Documents boundary behavior: when rewinding past 0s, the production code
        // does not clamp the value. It passes a negative Duration to seek().
        // Whether MediaPlayer.seek silently clamps to 0 is implementation-dependent.
        setField("currentEpisode", mockPlayer1);
        Duration currentTime = Duration.seconds(2.0);
        when(mockPlayer1.getCurrentTime()).thenReturn(currentTime);

        model.skipOrRewind(-5.0);

        // Production code computes 2.0 + (-5.0) = -3.0 seconds with no clamping
        verify(mockPlayer1).seek(Duration.seconds(-3.0));
    }

    // --- readFile tests ---

    @Test
    void testReadFile_emptyString_returnsEarlyDoesNothing() throws Exception {
        // readFile with empty string should return immediately without modifying state
        HashMap<String, MediaPlayer> originalPlaylist = new LinkedHashMap<>();
        setField("episodePlaylist", originalPlaylist);

        model.readFile("");

        // Playlist should remain unchanged (empty)
        assertTrue(model.getCollection().isEmpty());
        // currentEpisodeName should remain null
        assertNull(model.getCurrentEpisode());
    }

    @Test
    void testReadFile_malformedUrl_notifiesObserversWithBadUrl() throws Exception {
        // readFile with a malformed URL (not a valid URL format) should call
        // setChanged() and notifyObservers() with a BADURL message.
        // PodcastModel extends Observable, so we can add an Observer to verify.
        java.util.Observer mockObserver = mock(java.util.Observer.class);
        model.addObserver(mockObserver);

        model.readFile("not a valid url ://malformed");

        // Verify the observer was notified with a PodcastMessage containing "BADURL"
        verify(mockObserver).update(eq(model), argThat(arg -> {
            if (arg instanceof PodcastMessage) {
                PodcastMessage msg = (PodcastMessage) arg;
                return "BADURL".equals(msg.getCommand());
            }
            return false;
        }));
    }

    // --- playEpisode null-guard bug documentation ---

    @Test
    void testPlayEpisode_episodeNotInPlaylist_throwsNPE() throws Exception {
        // Documents a known bug in the production code:
        // playEpisode uses currentEpisode.equals(null) as a null check, but when
        // the episode name is not in the playlist, episodePlaylist.get() returns null,
        // and calling .equals(null) on a null reference throws NullPointerException.
        // The intended behavior was to return early, but the code is defective.
        LinkedHashMap<String, MediaPlayer> playlist = new LinkedHashMap<>();
        playlist.put("ep1", mockPlayer1);
        setField("episodePlaylist", playlist);

        assertThrows(NullPointerException.class, () -> {
            model.playEpisode("nonexistent_episode");
        });
    }
}
