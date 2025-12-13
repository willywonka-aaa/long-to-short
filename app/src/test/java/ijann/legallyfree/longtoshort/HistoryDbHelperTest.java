package ijann.legallyfree.longtoshort;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class HistoryDbHelperTest {

    private HistoryDbHelper dbHelper;
    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        dbHelper = new HistoryDbHelper(context);
    }

    @After
    public void tearDown() {
        dbHelper.close();
    }

    @Test
    public void testDatabaseCreation() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        assertNotNull(db);
        assertTrue(db.isOpen());
    }

    @Test
    public void testAddAndRetrieveHistory() {
        dbHelper.addHistoryItem("https://example.com", "https://is.gd/xyz", "is.gd");

        Cursor cursor = dbHelper.getAllHistory();
        assertNotNull(cursor);
        assertTrue(cursor.moveToFirst());

        int longUrlIndex = cursor.getColumnIndexOrThrow("original_url");
        int shortUrlIndex = cursor.getColumnIndexOrThrow("short_url");
        
        assertEquals("https://example.com", cursor.getString(longUrlIndex));
        assertEquals("https://is.gd/xyz", cursor.getString(shortUrlIndex));
        
        cursor.close();
    }
}
