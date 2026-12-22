package de.danoeh.antennapod.activity;

import android.app.Application;
import androidx.fragment.app.Fragment;
import de.danoeh.antennapod.ui.screen.InboxFragment;
import de.danoeh.antennapod.ui.screen.queue.QueueFragment;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class)
public class PlayerPaneTest {
    @Test
    public void unfoldedQueueAndInboxShareAvailableWidthAfterNavigation() {
        assertEquals(1033, MainActivity.playerPaneWidth(new QueueFragment(), (890 - 89) * 3, 3));
        assertEquals(936, MainActivity.playerPaneWidth(new InboxFragment(), (890 - 233) * 3, 3));
    }

    @Test
    public void preservesRoomForListAndControls() {
        assertEquals(0, MainActivity.playerPaneWidth(new QueueFragment(), 623, 1));
        assertEquals(312, MainActivity.playerPaneWidth(new InboxFragment(), 624, 1));
        assertEquals(420, MainActivity.playerPaneWidth(new QueueFragment(), 1200, 1));
    }

    @Test
    public void otherScreensKeepBottomPlayer() {
        assertEquals(0, MainActivity.playerPaneWidth(new Fragment(), 1200, 1));
    }
}
