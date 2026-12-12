package de.danoeh.antennapod.playback.service;

import android.content.Context;
import de.danoeh.antennapod.model.feed.Feed;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedPreferences;
import de.danoeh.antennapod.net.sync.serviceinterface.SynchronizationQueue;
import de.danoeh.antennapod.net.sync.serviceinterface.SynchronizationQueueStub;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.storage.database.FeedDatabaseWriter;
import de.danoeh.antennapod.storage.database.PodDBAdapter;
import de.danoeh.antennapod.storage.preferences.UserPreferences;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.util.ArrayList;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class Media3PlaybackServiceTest {
    private final FeedItem item = new FeedItem();

    @Before
    public void setUp() {
        Context context = RuntimeEnvironment.getApplication();
        UserPreferences.init(context);
        SynchronizationQueue.setInstance(new SynchronizationQueueStub());
        PodDBAdapter.init(context);
        PodDBAdapter.deleteDatabase();
        Feed feed = new Feed("https://example.com/feed", null, "Podcast", null, null);
        feed.setItems(new ArrayList<>());
        feed.getPreferences().setAutoDeleteAction(FeedPreferences.AutoDeleteAction.ALWAYS);
        FeedDatabaseWriter.updateFeed(context, feed, false);
        item.setFeed(feed);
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
}
