package ijann.legallyfree.longtoshort;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class AboutActivityTest {

    @Test
    public void testActivityLaunch() {
        AboutActivity activity = Robolectric.buildActivity(AboutActivity.class).create().visible().get();
        assertNotNull(activity);
    }

    @Test
    public void testLinksPresent() {
        AboutActivity activity = Robolectric.buildActivity(AboutActivity.class).create().visible().get();
        
        assertNotNull(activity.findViewById(R.id.originalCodeCredit));
        assertNotNull(activity.findViewById(R.id.iconCredit));
        assertNotNull(activity.findViewById(R.id.svgRepoCreditLayout));
    }
}
