import javafx.scene.media.MediaPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PodcastController. Verifies that each controller method
 * correctly delegates to the corresponding model method.
 */
@ExtendWith(MockitoExtension.class)
public class PodcastControllerTest {

    @Mock
    private PodcastModel mockModel;

    private PodcastController controller;

    @BeforeEach
    void setUp() {
        controller = new PodcastController(mockModel);
    }

    @Test
    void testPlayEpisode_delegatesToModel() {
        controller.playEpisode("Episode 1");
        verify(mockModel).playEpisode("Episode 1");
    }

    @Test
    void testAddEpisode_delegatesToModel() {
        controller.addEpisode("Episode 1", "http://example.com/ep1.mp3");
        verify(mockModel).addEpisode("Episode 1", "http://example.com/ep1.mp3");
    }

    @Test
    void testPauseEpisode_delegatesToModel() {
        controller.pauseEpisode();
        verify(mockModel).pauseEpisode();
    }

    @Test
    void testStopEpisode_delegatesToModel() {
        controller.stopEpisode();
        verify(mockModel).stopEpisode();
    }

    @Test
    void testSetRate_delegatesToModel() {
        controller.setRate(2.0);
        verify(mockModel).setRate(2.0);
    }

    @Test
    void testFastForward_delegatesToModel() {
        controller.fastForward(1.5);
        verify(mockModel).fastForward(1.5);
    }

    @Test
    void testIsEpisodePlaying_delegatesToModel() {
        when(mockModel.isEpisodePlaying()).thenReturn(true);
        assertTrue(controller.isEpisodePlaying());
        verify(mockModel).isEpisodePlaying();
    }

    @Test
    void testIsEpisodePlaying_returnsFalse() {
        when(mockModel.isEpisodePlaying()).thenReturn(false);
        assertFalse(controller.isEpisodePlaying());
        verify(mockModel).isEpisodePlaying();
    }

    @Test
    void testRemoveEpisode_delegatesToModel_returnsTrue() {
        when(mockModel.removeEpisode("Episode 1")).thenReturn(true);
        assertTrue(controller.removeEpisode("Episode 1"));
        verify(mockModel).removeEpisode("Episode 1");
    }

    @Test
    void testRemoveEpisode_delegatesToModel_returnsFalse() {
        when(mockModel.removeEpisode("Nonexistent")).thenReturn(false);
        assertFalse(controller.removeEpisode("Nonexistent"));
        verify(mockModel).removeEpisode("Nonexistent");
    }

    @Test
    void testRepeatEpisode_callsRepeatingEpisode() {
        controller.repeatEpisode();
        verify(mockModel).repeatingEpisode();
    }

    @Test
    void testGetAllEpisodeNames_callsGetCollectionKeySet() {
        HashMap<String, MediaPlayer> mockPlaylist = new HashMap<>();
        mockPlaylist.put("ep1", null);
        mockPlaylist.put("ep2", null);
        when(mockModel.getCollection()).thenReturn(mockPlaylist);

        Set<String> result = controller.getAllEpisodeNames();

        verify(mockModel).getCollection();
        assertEquals(2, result.size());
        assertTrue(result.contains("ep1"));
        assertTrue(result.contains("ep2"));
    }

    @Test
    void testGetAllPodcasts_delegatesToModel() {
        HashMap<String, HashMap<String, MediaPlayer>> mockPodcasts = new HashMap<>();
        when(mockModel.getAllPodcasts()).thenReturn(mockPodcasts);

        HashMap<String, HashMap<String, MediaPlayer>> result = controller.getAllPodcasts();

        verify(mockModel).getAllPodcasts();
        assertEquals(mockPodcasts, result);
    }

    @Test
    void testReadFile_delegatesToModel() {
        controller.readFile("http://example.com/rss");
        verify(mockModel).readFile("http://example.com/rss");
    }

    @Test
    void testNextEpisode_callsSkipEpisode() {
        controller.nextEpisode();
        verify(mockModel).skipEpisode();
    }

    @Test
    void testPreviousEpisode_delegatesToModel() {
        controller.previousEpisode();
        verify(mockModel).previousEpisode();
    }

    @Test
    void testShufflePodcast_delegatesToModel_true() {
        controller.shufflePodcast(true);
        verify(mockModel).shufflePodcast(true);
    }

    @Test
    void testShufflePodcast_delegatesToModel_false() {
        controller.shufflePodcast(false);
        verify(mockModel).shufflePodcast(false);
    }

    @Test
    void testGetCurrentEpisode_delegatesToModel() {
        when(mockModel.getCurrentEpisode()).thenReturn("Current Episode");
        String result = controller.getCurrentEpisode();
        verify(mockModel).getCurrentEpisode();
        assertEquals("Current Episode", result);
    }

    @Test
    void testSkipOrRewind_delegatesToModel() {
        controller.skipOrRewind(10.0);
        verify(mockModel).skipOrRewind(10.0);
    }

    @Test
    void testSkipOrRewind_negativeAmount() {
        controller.skipOrRewind(-5.0);
        verify(mockModel).skipOrRewind(-5.0);
    }
}
