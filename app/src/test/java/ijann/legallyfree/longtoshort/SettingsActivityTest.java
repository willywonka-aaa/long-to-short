package ijann.legallyfree.longtoshort;

import static org.junit.Assert.assertNotNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class SettingsActivityTest {

    @Test
    public void testActivityLaunch() {
        SettingsActivity activity = Robolectric.buildActivity(SettingsActivity.class).create().visible().get();
        assertNotNull(activity);
        
        assertNotNull(activity.findViewById(R.id.themeSpinner));
        assertNotNull(activity.findViewById(R.id.colorSpinner));
        assertNotNull(activity.findViewById(R.id.aboutLayout));
    }
}
