package ijann.legallyfree.longtoshort;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private HistoryDbHelper dbHelper;
    private TextView emptyView;

    // Launcher for creating CSV file
    private final ActivityResultLauncher<String> createCsvLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/csv"),
            uri -> {
                if (uri != null) {
                    exportToCsv(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        
        // Enable back button in toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.history);
        }

        dbHelper = new HistoryDbHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        emptyView = findViewById(R.id.emptyView);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        loadHistory();
    }

    private void loadHistory() {
        List<HistoryItem> items = new ArrayList<>();
        Cursor cursor = dbHelper.getAllHistory();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(HistoryDbHelper.COLUMN_ID));
                String original = cursor.getString(cursor.getColumnIndexOrThrow(HistoryDbHelper.COLUMN_ORIGINAL_URL));
                String shortened = cursor.getString(cursor.getColumnIndexOrThrow(HistoryDbHelper.COLUMN_SHORT_URL));
                String service = cursor.getString(cursor.getColumnIndexOrThrow(HistoryDbHelper.COLUMN_SERVICE));
                long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(HistoryDbHelper.COLUMN_TIMESTAMP));
                items.add(new HistoryItem(id, original, shortened, service, timestamp));
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (items.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter = new HistoryAdapter(items);
            recyclerView.setAdapter(adapter);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_history, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_export) {
            if (adapter != null && adapter.getItemCount() > 0) {
                createCsvLauncher.launch("history.csv");
            } else {
                Toast.makeText(this, R.string.no_history, Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.action_clear_history) {
             new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(R.string.clear_history)
                .setMessage("Are you sure you want to delete all history?")
                .setPositiveButton(android.R.string.yes, (dialog, which) -> {
                    dbHelper.clearHistory();
                    loadHistory();
                    Toast.makeText(this, R.string.history_cleared, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.no, null)
                .show();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void exportToCsv(Uri uri) {
        if (adapter == null) return;
        List<HistoryItem> items = adapter.getItems();
        StringBuilder csv = new StringBuilder();
        csv.append("Date,Service,Short URL,Original URL\n");
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        
        for (HistoryItem item : items) {
            String date = sdf.format(new Date(item.getTimestamp()));
            csv.append("\"").append(date).append("\",");
            csv.append("\"").append(item.getService()).append("\",");
            csv.append("\"").append(item.getShortUrl()).append("\",");
            csv.append("\"").append(item.getOriginalUrl()).append("\"\n");
        }
        
        try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
             if (outputStream != null) {
                 outputStream.write(csv.toString().getBytes());
                 Toast.makeText(this, R.string.export_success, Toast.LENGTH_SHORT).show();
             }
        } catch (IOException e) {
            Toast.makeText(this, R.string.export_fail, Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    // Inner Adapter Class
    private class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
        private final List<HistoryItem> items;
        private final SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

        public HistoryAdapter(List<HistoryItem> items) {
            this.items = items;
        }
        
        public List<HistoryItem> getItems() {
            return items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            HistoryItem item = items.get(position);
            holder.textShortUrl.setText(item.getShortUrl());
            holder.textOriginalUrl.setText(item.getOriginalUrl());
            holder.textServiceDate.setText(item.getService() + " • " + sdf.format(new Date(item.getTimestamp())));

            holder.btnCopyShort.setOnClickListener(v -> copyToClipboard(item.getShortUrl(), "Short URL Copied"));
            holder.btnCopyOriginal.setOnClickListener(v -> copyToClipboard(item.getOriginalUrl(), "Original URL Copied"));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
        
        private void copyToClipboard(String text, String message) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("liteshort history", text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(HistoryActivity.this, message, Toast.LENGTH_SHORT).show();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView textShortUrl, textOriginalUrl, textServiceDate;
            ImageButton btnCopyShort;
            Button btnCopyOriginal;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                textShortUrl = itemView.findViewById(R.id.textShortUrl);
                textOriginalUrl = itemView.findViewById(R.id.textOriginalUrl);
                textServiceDate = itemView.findViewById(R.id.textServiceDate);
                btnCopyShort = itemView.findViewById(R.id.btnCopyShort);
                btnCopyOriginal = itemView.findViewById(R.id.btnCopyOriginal);
            }
        }
    }
}
