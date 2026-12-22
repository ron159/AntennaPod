package de.danoeh.antennapod.playback.service;

import android.content.Context;
import androidx.media3.exoplayer.ExoPlayer;
import de.danoeh.antennapod.event.settings.SkipIntroEndingChangedEvent;
import de.danoeh.antennapod.event.settings.SpeedPresetChangedEvent;
import de.danoeh.antennapod.model.feed.Feed;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedMedia;
import de.danoeh.antennapod.model.feed.FeedPreferences;
import de.danoeh.antennapod.net.sync.serviceinterface.SynchronizationQueue;
import de.danoeh.antennapod.net.sync.serviceinterface.SynchronizationQueueStub;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.storage.database.FeedDatabaseWriter;
import de.danoeh.antennapod.storage.database.PodDBAdapter;
import de.danoeh.antennapod.storage.preferences.PlaybackPreferences;
import de.danoeh.antennapod.storage.preferences.UserPreferences;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.util.ReflectionHelpers;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@RunWith(RobolectricTestRunner.class)
public class Media3PlaybackServiceTest {
    private final FeedItem item = new FeedItem();

    @Before
    public void setUp() {
        Context context = RuntimeEnvironment.getApplication();
        UserPreferences.init(context);
        PlaybackPreferences.init(context);
        SynchronizationQueue.setInstance(new SynchronizationQueueStub());
        PodDBAdapter.init(context);
        PodDBAdapter.deleteDatabase();
        Feed feed = new Feed("https://example.com/feed", null, "Podcast", null, null);
        feed.setItems(new ArrayList<>());
        item.setFeed(feed);
        item.setItemIdentifier("id");
        item.setTitle("Episode");
        item.setMedia(new FeedMedia(item, "https://example.com/a", 1, "audio/mpeg"));
        feed.getItems().add(item);
        feed.getPreferences().setAutoDeleteAction(FeedPreferences.AutoDeleteAction.ALWAYS);
        FeedDatabaseWriter.updateFeed(context, feed, false);
        item.setFeedId(feed.getId());
    }

    @After
    public void tearDown() {
        PodDBAdapter.tearDownTests();
    }

    @Test
    public void honorsAutoDeleteChangeAfterLoadingEpisode() throws Exception {
        assertTrue(Media3PlaybackService.shouldAutoDelete(item));
        FeedPreferences settings = DBReader.getFeed(item.getFeedId(), false, 0, 0).getPreferences();
        settings.setAutoDeleteAction(FeedPreferences.AutoDeleteAction.NEVER);
        DBWriter.setFeedPreferences(settings).get();
        assertFalse(Media3PlaybackService.shouldAutoDelete(item));
    }

    @Test
    public void keepsProtectedFavoriteEvenWhenPodcastAlwaysDeletes() {
        item.addTag(FeedItem.TAG_FAVORITE);
        assertFalse(Media3PlaybackService.shouldAutoDelete(item));
    }

    @Test
    public void keepsEpisodeFavoritedElsewhereDuringPlayback() throws Exception {
        FeedPreferences settings = item.getFeed().getPreferences();
        settings.setAutoDeleteAction(FeedPreferences.AutoDeleteAction.NEVER);
        DBWriter.setFeedPreferences(settings).get();
        FeedItem loaded = DBReader.getFeedItem(item.getId());
        DBWriter.addFavoriteItems(Collections.singletonList(item)).get();
        settings.setAutoDeleteAction(FeedPreferences.AutoDeleteAction.ALWAYS);
        DBWriter.setFeedPreferences(settings).get();
        assertFalse(loaded.isTagged(FeedItem.TAG_FAVORITE));
        assertTrue(DBReader.getFeedItem(item.getId()).isTagged(FeedItem.TAG_FAVORITE));
        assertFalse(Media3PlaybackService.shouldAutoDelete(loaded));
    }

    @Test
    public void onlyAppliesSettingsForTheLoadedPodcast() {
        Media3PlaybackService service = Robolectric.buildService(Media3PlaybackService.class).get();
        ExoPlayer player = mock(ExoPlayer.class);
        ReflectionHelpers.setField(service, "player", player);
        ReflectionHelpers.setField(service, "exoPlayer", player);
        ReflectionHelpers.setField(service, "currentPlayable", item.getMedia());
        long feedId = item.getFeedId();
        service.skipIntroEndingChanged(new SkipIntroEndingChangedEvent(10, 20, feedId));
        service.skipIntroEndingChanged(new SkipIntroEndingChangedEvent(30, 40, feedId + 1));
        assertEquals(10, item.getFeed().getPreferences().getFeedSkipIntro());
        assertEquals(20, item.getFeed().getPreferences().getFeedSkipEnding());

        service.speedPresetChanged(new SpeedPresetChangedEvent(2f, feedId + 1, FeedPreferences.SkipSilence.OFF));
        verifyNoInteractions(player);
        service.speedPresetChanged(new SpeedPresetChangedEvent(1.5f, feedId, FeedPreferences.SkipSilence.AGGRESSIVE));
        verify(player).setPlaybackSpeed(1.5f);
        verify(player).setSkipSilenceEnabled(true);
        UserPreferences.setPlaybackSpeed(1.25f);
        UserPreferences.setSkipSilence(false);
        service.speedPresetChanged(new SpeedPresetChangedEvent(FeedPreferences.SPEED_USE_GLOBAL, feedId,
                FeedPreferences.SkipSilence.GLOBAL));
        verify(player).setPlaybackSpeed(1.25f);
        verify(player).setSkipSilenceEnabled(false);
    }
}
