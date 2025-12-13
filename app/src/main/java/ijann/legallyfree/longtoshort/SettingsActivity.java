package ijann.legallyfree.longtoshort;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        setupThemeSpinner();
        setupColorSpinner();
        
        View aboutLayout = findViewById(R.id.aboutLayout);
        aboutLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void setupThemeSpinner() {
        Spinner themeSpinner = findViewById(R.id.themeSpinner);
        String[] themes = getResources().getStringArray(R.array.theme_options);
        String[] values = {ThemeHelper.THEME_SYSTEM, ThemeHelper.THEME_LIGHT, ThemeHelper.THEME_DARK, ThemeHelper.THEME_AMOLED};
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, themes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        themeSpinner.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences("liteshort", 0);
        String currentTheme = prefs.getString(ThemeHelper.PREF_THEME, ThemeHelper.THEME_SYSTEM);
        
        int position = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(currentTheme)) {
                position = i;
                break;
            }
        }
        themeSpinner.setSelection(position);

        themeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String newValue = values[position];
                if (!newValue.equals(currentTheme)) {
                    prefs.edit().putString(ThemeHelper.PREF_THEME, newValue).apply();
                    // Restart to apply
                     restartApp();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupColorSpinner() {
        Spinner colorSpinner = findViewById(R.id.colorSpinner);
        String[] colors = getResources().getStringArray(R.array.color_options);
        String[] values = {ThemeHelper.COLOR_DEFAULT, ThemeHelper.COLOR_BLUE, ThemeHelper.COLOR_RED, ThemeHelper.COLOR_GREEN, ThemeHelper.COLOR_GRAPHITE};
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, colors);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        colorSpinner.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences("liteshort", 0);
        String currentColor = prefs.getString(ThemeHelper.PREF_COLOR, ThemeHelper.COLOR_DEFAULT);
        
        int position = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(currentColor)) {
                position = i;
                break;
            }
        }
        colorSpinner.setSelection(position);

        colorSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String newValue = values[position];
                if (!newValue.equals(currentColor)) {
                    prefs.edit().putString(ThemeHelper.PREF_COLOR, newValue).apply();
                    // Restart to apply
                    restartApp();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void restartApp() {
        Intent k = new Intent(this, MainActivity.class);
        k.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(k);
        finish();
    }
}
