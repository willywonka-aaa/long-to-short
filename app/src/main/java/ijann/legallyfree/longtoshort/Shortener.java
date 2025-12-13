package ijann.legallyfree.longtoshort;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.AsyncTask;
import com.google.android.material.snackbar.Snackbar;
import android.view.View;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class Shortener extends AsyncTask<String, Void, JSONObject> {

    private View view;
    private Context context;
    private ClipboardManager clipman;
    private boolean shouldCopy;

    // Used for MainActivity
    Shortener(View v, ClipboardManager clipman) {
        this.view = v;
        this.clipman = clipman;
    }

    // Used for QS Tile
    Shortener(Context context, ClipboardManager clipman) {
        this.context = context;
        this.clipman = clipman;
    }

    protected JSONObject doInBackground(String... strings) {
        String service = strings[0];
        String serverUrl = strings[1];
        String longUrl = strings[2];
        String shortCode = (strings.length > 3) ? strings[3] : "";

        try {
            HttpURLConnection conn;
            if (service.equals("Custom")) {
                // Custom (Original Liteshort) implementation
                String options = "&long=" + URLEncoder.encode(longUrl, "UTF-8");
                if (!shortCode.isEmpty()) {
                    options += "&custom=" + URLEncoder.encode(shortCode, "UTF-8");
                }
                
                URL url = new URL(serverUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setDoOutput(true);
                conn.setInstanceFollowRedirects(true);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setRequestProperty("Accept", "application/json");

                byte[] postData = options.getBytes(StandardCharsets.UTF_8);
                try (DataOutputStream wr = new DataOutputStream(conn.getOutputStream())) {
                    wr.write(postData);
                }
            } else if (service.equals("is.gd") || service.equals("v.gd")) {
                // is.gd / v.gd implementation
                String baseUrl = service.equals("is.gd") ? "https://is.gd/create.php" : "https://v.gd/create.php";
                String urlString = baseUrl + "?format=json&url=" + URLEncoder.encode(longUrl, "UTF-8");
                if (!shortCode.isEmpty()) {
                    urlString += "&shorturl=" + URLEncoder.encode(shortCode, "UTF-8");
                }
                
                URL url = new URL(urlString);
                conn = (HttpURLConnection) url.openConnection();
                conn.setInstanceFollowRedirects(true);
                conn.setRequestMethod("GET");
            } else if (service.equals("TinyURL")) {
                 // TinyURL implementation
                String urlString = "https://tinyurl.com/api-create.php?url=" + URLEncoder.encode(longUrl, "UTF-8");
                if (!shortCode.isEmpty()) {
                     urlString += "&alias=" + URLEncoder.encode(shortCode, "UTF-8");
                }
                
                URL url = new URL(urlString);
                conn = (HttpURLConnection) url.openConnection();
                conn.setInstanceFollowRedirects(true);
                conn.setRequestMethod("GET");
            } else {
                handleReturn(false, "Unknown service");
                return null;
            }

            int responseCode = conn.getResponseCode();
            BufferedReader in;
            if (responseCode >= 400) {
                 in = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
            } else {
                 in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            }

            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            
            if (responseCode >= 400) {
                 if (responseCode == 422 && service.equals("TinyURL")) {
                     throw new IOException("The custom alias '" + shortCode + "' is not available (or not supported) on TinyURL.");
                 }
                 throw new IOException("Server Error (" + responseCode + "): " + response.toString());
            }

            JSONObject resultJSON = new JSONObject();
            if (service.equals("Custom") || service.equals("is.gd") || service.equals("v.gd")) {
                resultJSON = new JSONObject(response.toString());
                if (service.equals("is.gd") || service.equals("v.gd")) {
                    if (resultJSON.has("shorturl")) {
                        // Standardize success key
                        resultJSON.put("result", resultJSON.getString("shorturl")); 
                    } else if (resultJSON.has("errorcode")) {
                        throw new IOException(resultJSON.getString("errormessage"));
                    }
                }
            } else if (service.equals("TinyURL")) {
                // TinyURL returns raw text
                String respStr = response.toString();
                if (respStr.startsWith("http")) {
                    resultJSON.put("result", respStr);
                } else {
                    throw new IOException(respStr);
                }
            }
            
            return resultJSON;

        } catch (IOException | JSONException e) {
            try {
                JSONObject error = new JSONObject();
                error.put("error", e.getMessage());
                return error;
            } catch (JSONException ignored) {
                return null;
            }
        }
    }

    protected void onPostExecute(JSONObject resultJSON) {
        if (resultJSON == null) {
            handleReturn(false, "Unknown Error");
            return;
        }
        
        try {
            if (resultJSON.has("error")) {
                handleReturn(false, resultJSON.getString("error"));
            } else {
                // Return true with link
                handleReturn(true, resultJSON.getString("result"));
                
                // Populate result field if MainActivity
                if (this.view != null) {
                    android.widget.EditText shortUrl = this.view.getRootView().findViewById(R.id.shorturl);
                    if (shortUrl != null) {
                       shortUrl.setText(resultJSON.getString("result"));
                    }
                    
                    // Save to History
                    // We need original URL and Service. These are in params. doInBackground doesn't pass them to onPostExecute.
                    // However, we can access them if we store them in the class or just quick-fetch from UI views since we are on UI thread and have 'view'.
                    try {
                        android.widget.EditText longUrlInput = this.view.getRootView().findViewById(R.id.longurl);
                        android.widget.AutoCompleteTextView serviceInput = this.view.getRootView().findViewById(R.id.serviceSpinner);
                        
                        String originalUrl = (longUrlInput != null) ? longUrlInput.getText().toString() : "Clipboard";
                        if (originalUrl.isEmpty()) originalUrl = "Clipboard/Share";
                        
                        String service = (serviceInput != null) ? serviceInput.getText().toString() : "Unknown";
                        
                        HistoryDbHelper dbHelper = new HistoryDbHelper(this.view.getContext());
                        dbHelper.addHistoryItem(originalUrl, resultJSON.getString("result"), service);
                        dbHelper.close();
                    } catch (Exception e) {
                        e.printStackTrace(); // Fail silently for history
                    }
                }
            }
        } catch (JSONException e) {
            // Return false with error
            handleReturn(false, e.toString());
        }
    }

    private void handleReturn(boolean success, String result) {
        // If MainActivity
        if (this.view != null) {
            if (success) {
                // Create popup with link to new short URL
                Snackbar sb = Snackbar.make(this.view, "Successfully shortened link! Now available at: " + result, 3500);

                // Add "Open" selection on popup
                OpenListener sbListener = new OpenListener();
                sbListener.setLink(result);
                sb.setAction(R.string.open_string, sbListener);

                sb.show();
                sb.setActionTextColor(Color.parseColor("#0087ff"));

                // If copy url checkbox is selected then put new url on clipboard
                if (this.shouldCopy) {
                    ClipData replaceData = ClipData.newPlainText("liteshort url", result);
                    this.clipman.setPrimaryClip(replaceData);
                }
            } else {
                new androidx.appcompat.app.AlertDialog.Builder(view.getContext())
                        .setTitle("Warning")
                        .setMessage(result)
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            }
            // If QS Tile
        } else if (this.context != null) {
            if (success) {
                // Put new url on clipboard and send toast
                ClipData replaceData = ClipData.newPlainText("liteshort url", result);
                this.clipman.setPrimaryClip(replaceData);
                Toast.makeText(this.context, "Successfully shortened link! Now available at: " + result, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this.context, "Failed: " + result, Toast.LENGTH_LONG).show();
            }
        }
    }

    // shouldCopy setter
    void setShouldCopy(boolean shouldCopy) {
        this.shouldCopy = shouldCopy;
    }
}
