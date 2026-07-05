package com.example.optiontrading;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class StockListActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_list);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        RecyclerView recyclerView = findViewById(R.id.recyclerViewStocks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Stock> stockList = new ArrayList<>();
        stockList.add(new Stock("Apple Inc.", "AAPL", "$175.20"));
        stockList.add(new Stock("Microsoft Corp.", "MSFT", "$415.50"));
        stockList.add(new Stock("Alphabet Inc.", "GOOGL", "$150.10"));
        stockList.add(new Stock("Amazon.com Inc.", "AMZN", "$180.30"));
        stockList.add(new Stock("Tesla Inc.", "TSLA", "$170.10"));
        stockList.add(new Stock("NVIDIA Corp.", "NVDA", "$880.50"));

        StockAdapter adapter = new StockAdapter(stockList, stock -> {
            showStockOptionsDialog(stock);
        });

        recyclerView.setAdapter(adapter);
    }

    private void showStockOptionsDialog(Stock stock) {
        String[] options = {"Buy", "Add to Watchlist"};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(stock.getName() + " (" + stock.getSymbol() + ")")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Buy option
                        Toast.makeText(this, "Buying " + stock.getSymbol() + " at " + stock.getPrice(), Toast.LENGTH_SHORT).show();
                        // Implement buy logic here
                    } else if (which == 1) {
                        // Watchlist option
                        addToWatchlist(stock);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addToWatchlist(Stock stock) {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("watchlist")
                .document(stock.getSymbol())
                .set(stock)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, stock.getName() + " added to watchlist", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to add to watchlist", Toast.LENGTH_SHORT).show();
                });
    }
}