package ijann.legallyfree.longtoshort;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

public class ThemeHelper {

    public static final String PREF_THEME = "app_theme";
    public static final String PREF_COLOR = "app_color";
    
    public static final String THEME_SYSTEM = "system";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";
    public static final String THEME_AMOLED = "amoled";

    public static final String COLOR_DEFAULT = "default";
    public static final String COLOR_BLUE = "blue";
    public static final String COLOR_RED = "red";
    public static final String COLOR_GREEN = "green";
    public static final String COLOR_GRAPHITE = "graphite";

    public static void applyTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("liteshort", 0);
        String theme = prefs.getString(PREF_THEME, THEME_SYSTEM);
        String color = prefs.getString(PREF_COLOR, COLOR_DEFAULT);

        // Apply Base Theme
        switch (theme) {
            case THEME_LIGHT:
                context.setTheme(R.style.AppTheme_Light);
                break;
            case THEME_DARK:
                context.setTheme(R.style.AppTheme_Dark);
                break;
            case THEME_AMOLED:
                context.setTheme(R.style.AppTheme_Amoled);
                break;
            case THEME_SYSTEM:
            default:
                context.setTheme(R.style.AppTheme); // Default/System
                break;
        }

        // Apply Color Overlay
        switch (color) {
            case COLOR_BLUE:
                context.getTheme().applyStyle(R.style.Overlay_Blue, true);
                break;
            case COLOR_RED:
                context.getTheme().applyStyle(R.style.Overlay_Red, true);
                break;
            case COLOR_GREEN:
                context.getTheme().applyStyle(R.style.Overlay_Green, true);
                break;
            case COLOR_GRAPHITE:
                context.getTheme().applyStyle(R.style.Overlay_Graphite, true);
                break;
            case COLOR_DEFAULT:
            default:
                // Default color is already in the base theme, or we apply it explicitly
                context.getTheme().applyStyle(R.style.Overlay_Default, true);
                break;
        }
    }
}
