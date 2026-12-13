package id.royan.latihantugasakhir;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {
    private SessionManager session;
    private List<Models.Transaction> transactionList;
    private List<Models.Transaction> filteredList;
    private HistoryAdapter adapter;
    private RecyclerView rvHistory;
    private LinearLayout emptyStateLayout;
    private EditText etSearchHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        BackNavigation.configure(this);
        AnalyticsHelper.logScreenView(this, "HistoryActivity");

        session = new SessionManager(this);
        transactionList = session.getTransactions();
        if (transactionList.isEmpty()) {
            Toast.makeText(this, "Belum ada transaksi", Toast.LENGTH_SHORT).show();
        }

        rvHistory = findViewById(R.id.rvHistory);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        etSearchHistory = findViewById(R.id.etSearchHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        filteredList = new ArrayList<>(transactionList);
        adapter = new HistoryAdapter(filteredList);
        rvHistory.setAdapter(adapter);
        updateEmptyState();

        etSearchHistory.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase(Locale.ROOT);
                filteredList.clear();
                for (Models.Transaction transaction : transactionList) {
                    String type = transaction.type == null
                            ? ""
                            : transaction.type.toLowerCase(Locale.ROOT);
                    String description = transaction.description == null
                            ? ""
                            : transaction.description.toLowerCase(Locale.ROOT);
                    if (type.contains(query) || description.contains(query)) {
                        filteredList.add(transaction);
                    }
                }
                adapter.updateList(filteredList);
                updateEmptyState();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void updateEmptyState() {
        boolean isEmpty = filteredList.isEmpty();
        rvHistory.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        emptyStateLayout.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }
}
