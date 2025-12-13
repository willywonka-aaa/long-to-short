package ijann.legallyfree.longtoshort;

import static org.junit.Assert.assertNotNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class LiteshortTileServiceTest {

    @Test
    public void testServiceCreation() {
        LiteshortTileService service = Robolectric.buildService(LiteshortTileService.class).create().get();
        assertNotNull(service);
    }
}
