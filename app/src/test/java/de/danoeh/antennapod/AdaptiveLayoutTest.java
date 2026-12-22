package de.danoeh.antennapod;

import android.app.Application;
import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigationrail.NavigationRailView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class)
public class AdaptiveLayoutTest {
    private View inflateMain() {
        Context context = new ContextThemeWrapper(RuntimeEnvironment.getApplication(),
                R.style.Theme_AntennaPod_Light_NoTitle);
        return LayoutInflater.from(context).inflate(R.layout.main, null);
    }

    @Test
    @Config(qualifiers = "sw626dp-w890dp-h626dp-land")
    public void unfoldedWindowUsesRailAndFiveColumns() {
        View root = inflateMain();
        assertTrue(root.getResources().getBoolean(R.bool.wide_layout));
        assertTrue(root.findViewById(R.id.bottomNavigationView) instanceof NavigationRailView);
        assertNotNull(root.findViewById(R.id.overview_coordinator_layout).findViewById(R.id.emptyPlayer));
        assertEquals(5, root.getResources().getInteger(R.integer.subscriptions_default_num_of_columns));
    }

    @Test
    @Config(qualifiers = "sw466dp-w466dp-h678dp-port")
    public void coverWindowUsesBottomBarAndThreeColumns() {
        View root = inflateMain();
        assertFalse(root.getResources().getBoolean(R.bool.wide_layout));
        assertTrue(root.findViewById(R.id.bottomNavigationView) instanceof BottomNavigationView);
        assertNull(root.findViewById(R.id.emptyPlayer));
        assertEquals(3, root.getResources().getInteger(R.integer.subscriptions_default_num_of_columns));
    }

    @Test
    @Config(qualifiers = "sw390dp-w844dp-h390dp-land")
    public void shortLandscapeWindowKeepsBottomBar() {
        View root = inflateMain();
        assertFalse(root.getResources().getBoolean(R.bool.wide_layout));
        assertTrue(root.findViewById(R.id.bottomNavigationView) instanceof BottomNavigationView);
    }
}
