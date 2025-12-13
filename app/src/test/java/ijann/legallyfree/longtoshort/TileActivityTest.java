package ijann.legallyfree.longtoshort;

import static org.junit.Assert.assertNotNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class TileActivityTest {

    @Test
    public void testActivityLaunch() {
        // TileActivity behaves like MainActivity but might have different intent flags or theme
        TileActivity activity = Robolectric.buildActivity(TileActivity.class).create().get();
        assertNotNull(activity);
    }
}
