package com.example.youtubevideosearch;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";
    private static final int MAX_RESULTS = 20;

    private EditText etSearchQuery;
    private Button btnSearch;
    private Spinner spinnerOrder, spinnerDuration, spinnerDate;
    private ProgressBar progressBar;
    private TextView tvStatusMessage;
    private RecyclerView recyclerView;
    private VideoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etSearchQuery = findViewById(R.id.etSearchQuery);
        btnSearch = findViewById(R.id.btnSearch);
        spinnerOrder = findViewById(R.id.spinnerOrder);
        spinnerDuration = findViewById(R.id.spinnerDuration);
        spinnerDate = findViewById(R.id.spinnerDate);
        progressBar = findViewById(R.id.progressBar);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);
        recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VideoAdapter();
        recyclerView.setAdapter(adapter);

        setupSpinners();

        btnSearch.setOnClickListener(v -> performSearch());
        etSearchQuery.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void setupSpinners() {
        String[] orders = {"Relevance", "View Count", "Rating", "Date"};
        spinnerOrder.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, orders));

        String[] durations = {"Any Duration", "Short (<4m)", "Medium (4-20m)", "Long (>20m)"};
        spinnerDuration.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, durations));

        String[] dates = {"Any Time", "Today", "This Week", "This Month"};
        spinnerDate.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dates));
    }

    private void performSearch() {
        String query = etSearchQuery.getText().toString().trim();

        if (query.isEmpty()) {
            etSearchQuery.setError("Please enter a search keyword");
            Toast.makeText(this, "Search query cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (API_KEY.trim().isEmpty()) {
            showError("Missing API Key. Please configure a valid YouTube API Key.");
            return;
        }

        hideKeyboard();
        showLoading(true);

        RetrofitClient.getApiService().searchVideos(
                "snippet",
                "video",
                query,
                MAX_RESULTS,
                getSelectedOrder(),
                getSelectedDuration(),
                getSelectedPublishedAfter(),
                API_KEY
        ).enqueue(new Callback<YouTubeResponse>() {
            @Override
            public void onResponse(@NonNull Call<YouTubeResponse> call, @NonNull Response<YouTubeResponse> response) {
                showLoading(false);

                if (response.code() == 400 || response.code() == 403) {
                    showError("Invalid API key or quota exceeded (Error " + response.code() + ").");
                    return;
                }

                if (!response.isSuccessful() || response.body() == null) {
                    showError("Server error occurred (Code: " + response.code() + ").");
                    return;
                }

                List<YouTubeResponse.VideoItem> items = response.body().getItems();
                if (items == null || items.isEmpty()) {
                    adapter.setVideos(null);
                    showError("No results found for \"" + query + "\".");
                } else {
                    tvStatusMessage.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.setVideos(items);
                }
            }

            @Override
            public void onFailure(@NonNull Call<YouTubeResponse> call, @NonNull Throwable t) {
                showLoading(false);
                showError("Network failure: Please check your internet connection.\n(" + t.getMessage() + ")");
            }
        });
    }

    private String getSelectedOrder() {
        switch (spinnerOrder.getSelectedItemPosition()) {
            case 1: return "viewCount";
            case 2: return "rating";
            case 3: return "date";
            default: return "relevance";
        }
    }

    private String getSelectedDuration() {
        switch (spinnerDuration.getSelectedItemPosition()) {
            case 1: return "short";
            case 2: return "medium";
            case 3: return "long";
            default: return null;
        }
    }

    private String getSelectedPublishedAfter() {
        int pos = spinnerDate.getSelectedItemPosition();
        if (pos == 0) return null;

        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        if (pos == 1) calendar.add(Calendar.DAY_OF_YEAR, -1);
        else if (pos == 2) calendar.add(Calendar.DAY_OF_YEAR, -7);
        else if (pos == 3) calendar.add(Calendar.MONTH, -1);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(calendar.getTime());
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            tvStatusMessage.setVisibility(View.GONE);
            recyclerView.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
        }
    }

    private void showError(String message) {
        recyclerView.setVisibility(View.GONE);
        tvStatusMessage.setVisibility(View.VISIBLE);
        tvStatusMessage.setText(message);
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}