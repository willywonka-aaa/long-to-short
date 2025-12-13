package ijann.legallyfree.longtoshort;

import static org.junit.Assert.assertNotNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class HistoryActivityTest {

    @Test
    public void testActivityLaunch() {
        HistoryActivity activity = Robolectric.buildActivity(HistoryActivity.class).create().visible().get();
        assertNotNull(activity);
        assertNotNull(activity.findViewById(R.id.recyclerView));
    }
}
