package ijann.legallyfree.longtoshort;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import com.google.android.material.snackbar.Snackbar;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.URLUtil;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import android.view.Menu;
import android.view.MenuItem;
import ijann.legallyfree.longtoshort.SecurityUtil;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    boolean shouldCopy = true;
    String[] services = {"is.gd", "TinyURL", "v.gd", "Custom"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        // Perform security checks (root detection, signature verification, SafetyNet attestation)
        SecurityUtil.checkSecurity(this);
        // Load main activity
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup Service Dropdown
        AutoCompleteTextView serviceInput = findViewById(R.id.serviceSpinner);
        ArrayAdapter<String> aa = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, services);
        serviceInput.setAdapter(aa);
        
        serviceInput.setOnItemClickListener((parent, view, position, id) -> {
            String item = services[position];
            TextInputLayout customLayout = findViewById(R.id.customServerUrlLayout);
            if (item.equals("Custom")) {
                customLayout.setVisibility(View.VISIBLE);
            } else {
                customLayout.setVisibility(View.GONE);
            }
        });

        // Load stored prefs
        EditText serverUrl = findViewById(R.id.customServerUrl);
        SharedPreferences settings = getApplicationContext().getSharedPreferences("liteshort", 0);
        serverUrl.setText(settings.getString("Server", ""));
        
        String currentService = settings.getString("Service", "is.gd");
        serviceInput.setText(currentService, false); // false = don't filter

        
        TextInputLayout customLayout = findViewById(R.id.customServerUrlLayout);
        if (currentService.equals("Custom")) {
            customLayout.setVisibility(View.VISIBLE);
        } else {
            customLayout.setVisibility(View.GONE);
        }
        
        // Info Icon Logic (Start Icon)
        TextInputLayout aliasLayout = findViewById(R.id.aliasLayout);
        aliasLayout.setStartIconOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Custom Alias Info")
                .setMessage("Custom aliases allow you to create your own short link (e.g. is.gd/myname).\n\n- Supported by: is.gd, v.gd\n- Minimum 5 characters\n- Must be unique")
                .setPositiveButton(android.R.string.ok, null)
                .show();
        });
        
        // Copy Icon Logic
        TextInputLayout shortUrlLayout = findViewById(R.id.shorturlLayout);
        EditText shortUrlInput = findViewById(R.id.shorturl);
        shortUrlLayout.setEndIconOnClickListener(v -> {
            String url = shortUrlInput.getText().toString();
            if (!url.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("liteshort url", url);
                clipboard.setPrimaryClip(clip);
                com.google.android.material.snackbar.Snackbar.make(v, "Copied to clipboard", 2000).show();
            }
        });

        // Auto-clear Short URL when Long URL is cleared
        EditText longUrlInput = findViewById(R.id.longurl);
        longUrlInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().isEmpty()) {
                    shortUrlInput.setText("");
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // Handle Share Intent
        Intent intent = getIntent();
        String action = intent.getAction();
        String type = intent.getType();

        if (Intent.ACTION_SEND.equals(action) && type != null) {
            if ("text/plain".equals(type)) {
                String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
                if (sharedText != null) {
                    longUrlInput.setText(sharedText);
                }
            }
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_history) {
            Intent intent = new Intent(this, HistoryActivity.class);
            startActivity(intent);
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    public void onShortenerResult(boolean success, String result) {
         if (success) {
            // Save to history
            TextView longUrlInput = findViewById(R.id.longurl);
            String longUrl = longUrlInput.getText().toString();
            // Fallback if longUrl is used from elsewhere or not captured here perfectly
            if (longUrl.isEmpty()) longUrl = "Clipboard/Share"; 
            
            // Get currently selected service
            AutoCompleteTextView serviceInput = findViewById(R.id.serviceSpinner);
            String service = serviceInput.getText().toString();
            
            HistoryDbHelper dbHelper = new HistoryDbHelper(this);
            dbHelper.addHistoryItem(longUrl, result, service);
            dbHelper.close();
         }
         // Shortener calls this via its onPostExecute logic if we refactor, or we can just hook into where Shortener finishes.
         // Actually Shortener is async task, so we need to pass context or callback.
    }

    public void onClick(View v) {
        // Hide keyboard
        hideKeyboard(this);

        // Put UI selections into variables
        AutoCompleteTextView serviceInput = findViewById(R.id.serviceSpinner);
        String service = serviceInput.getText().toString();

        EditText TextServerUrl = findViewById(R.id.customServerUrl);
        EditText TextLongUrl = findViewById(R.id.longurl);
        EditText TextShortUrl = findViewById(R.id.shorturl);
        EditText TextAlias = findViewById(R.id.aliasInput);

        // Create preferences to store server URL
        SharedPreferences settings = getApplicationContext().getSharedPreferences("liteshort", 0);
        SharedPreferences.Editor editor = settings.edit();

        // Create storage for long url
        String longUrl = "";

        // Create clipboard manager for later
        ClipboardManager clipboard = (ClipboardManager) v.getContext().getSystemService(Context.CLIPBOARD_SERVICE);

        // Get the first item off of the primary clipboard if exists
        String dataUri = "";
        if (clipboard.getPrimaryClip() != null) {
            ClipData data = clipboard.getPrimaryClip();
            dataUri = data.getItemAt(0).getText().toString();
        }

        // Check to see if something is inputted in the long URL box
        if (!String.valueOf(TextLongUrl.getText()).isEmpty()) {
            longUrl = TextLongUrl.getText().toString();
        } else if (!dataUri.isEmpty() && URLUtil.isNetworkUrl(dataUri)) {
            // If no value in box, check to see if the clipboard has an URL
            longUrl = dataUri;
        } else {
            Snackbar.make(v, "Copied item is not a URL and no long URL supplied.", 3000).show();
            return;
        }

        // Create instance of shortened and set it to copy or not based on checkbox
        Shortener shortener = new Shortener(v, clipboard);
        shortener.setShouldCopy(shouldCopy);

        // Execute shortener
        String serverUrl = "";
        if (service.equals("Custom")) {
             serverUrl = TextServerUrl.getText().toString();
             if (serverUrl.isEmpty()) {
                 Snackbar.make(v, "Please enter a Custom Server URL", 3000).show();
                 return;
             }
        }
        
        String customAlias = TextAlias.getText().toString();
        shortener.execute(service, serverUrl, longUrl, customAlias);

        // Put settings into config
        editor.putString("Server", TextServerUrl.getText().toString());
        editor.putString("Service", service);
        editor.apply();
    }
    
    public void onCheckboxClicked(View view) {
        // Set value to whether box is checked or not
        shouldCopy = ((CheckBox) view).isChecked();
    }


    public static void hideKeyboard(Activity activity) { // https://stackoverflow.com/a/17789187
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        //Find the currently focused view, so we can grab the correct window token from it.
        View view = activity.getCurrentFocus();
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}

