package ijann.legallyfree.longtoshort;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class ShortenerTest {

    @Test
    public void testInstantiationWithView() {
        View view = mock(View.class);
        ClipboardManager clipman = mock(ClipboardManager.class);
        Shortener shortener = new Shortener(view, clipman);
        assertNotNull(shortener);
    }

    @Test
    public void testInstantiationWithContext() {
        Context context = mock(Context.class);
        ClipboardManager clipman = mock(ClipboardManager.class);
        Shortener shortener = new Shortener(context, clipman);
        assertNotNull(shortener);
    }
    
    @Test
    public void testSetShouldCopy() {
        View view = mock(View.class);
        ClipboardManager clipman = mock(ClipboardManager.class);
        Shortener shortener = new Shortener(view, clipman);
        shortener.setShouldCopy(true);
        // Field private, checking no exception
    }
}
