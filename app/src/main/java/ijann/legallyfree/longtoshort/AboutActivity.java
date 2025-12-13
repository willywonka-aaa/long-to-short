package ijann.legallyfree.longtoshort;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.about_title);
        }
        
        TextView versionText = findViewById(R.id.versionText);
        try {
            String versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            versionText.setText(getString(R.string.version) + " " + versionName);
        } catch (Exception e) {
            versionText.setText(getString(R.string.version));
        }

        findViewById(R.id.originalCodeCredit).setOnClickListener(v -> openUrl("https://github.com/132ikl/liteshort-android?tab=readme-ov-file"));
        findViewById(R.id.iconCredit).setOnClickListener(v -> openUrl("https://tympanus.net/codrops/2019/01/18/freebie-emojious-icons-ai-svg-png/?ref=svgrepo.com"));
        findViewById(R.id.svgRepoCreditLayout).setOnClickListener(v -> openUrl("https://www.svgrepo.com"));
    }

    private void openUrl(String url) {
        try {
            android.content.Intent browserIntent = new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url));
            startActivity(browserIntent);
        } catch (Exception e) {
            // Ignore if no browser
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
