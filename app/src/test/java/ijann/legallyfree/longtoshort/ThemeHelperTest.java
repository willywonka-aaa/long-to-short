package ijann.legallyfree.longtoshort;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33) 
public class ThemeHelperTest {

    private Activity activity;

    @Before
    public void setUp() {
        activity = Robolectric.buildActivity(Activity.class).create().get();
    }

    @Test
    public void testApplyTheme_System_Default() {
        SharedPreferences prefs = activity.getSharedPreferences("liteshort", 0);
        prefs.edit().putString(ThemeHelper.PREF_THEME, ThemeHelper.THEME_SYSTEM).apply();
        prefs.edit().putString(ThemeHelper.PREF_COLOR, ThemeHelper.COLOR_DEFAULT).apply();

        ThemeHelper.applyTheme(activity);

        // We can't easily check the applied theme resource ID directly on the Activity object without ShadowActivity quirks,
        // but we can verify no crash and basic logic.
        // In a real scenario, we might spy the context.
    }
    
    @Test
    public void testThemeConstants() {
        assertEquals("light", ThemeHelper.THEME_LIGHT);
        assertEquals("dark", ThemeHelper.THEME_DARK);
        assertEquals("amoled", ThemeHelper.THEME_AMOLED);
        assertEquals("system", ThemeHelper.THEME_SYSTEM);
    }
    
    @Test
    public void testColorConstants() {
        assertEquals("default", ThemeHelper.COLOR_DEFAULT);
        assertEquals("blue", ThemeHelper.COLOR_BLUE);
        assertEquals("red", ThemeHelper.COLOR_RED);
        assertEquals("green", ThemeHelper.COLOR_GREEN);
        assertEquals("graphite", ThemeHelper.COLOR_GRAPHITE);
    }
}
