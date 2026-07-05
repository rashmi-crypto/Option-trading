package com.example.optiontrading;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvUserName, tvBalance;
    private Button btnLogout;
    private RecyclerView rvWatchlist;
    private StockAdapter watchlistAdapter;
    private List<Stock> watchlist = new ArrayList<>();
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvUserName = findViewById(R.id.tvUserName);
        tvBalance = findViewById(R.id.tvBalance);
        btnLogout = findViewById(R.id.btnLogout);
        rvWatchlist = findViewById(R.id.rvWatchlist);

        rvWatchlist.setLayoutManager(new LinearLayoutManager(this));
        watchlistAdapter = new StockAdapter(watchlist, stock -> {
            showWatchlistOptionsDialog(stock);
        });
        rvWatchlist.setAdapter(watchlistAdapter);

        findViewById(R.id.btnViewStocks).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, StockListActivity.class));
        });

        loadUserData();
        loadWatchlist();

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        findViewById(R.id.rlNifty).setOnClickListener(v -> {
            showTradeDialog("NIFTY 24400 CE", 120.50);
        });

        findViewById(R.id.rlBankNifty).setOnClickListener(v -> {
            showTradeDialog("BANKNIFTY 52500 PE", 350.20);
        });
    }

    private void loadUserData() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        Double balance = documentSnapshot.getDouble("balance");
                        tvUserName.setText("Welcome, " + name);
                        tvBalance.setText("₹ " + String.format("%.2f", balance));
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Error loading data", Toast.LENGTH_SHORT).show();
                });
    }

    private void showTradeDialog(String optionName, double price) {
        // Simple mock trade dialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Trade " + optionName)
                .setMessage("Price: ₹" + price + "\nLot size: 50\nTotal: ₹" + (price * 50))
                .setPositiveButton("Buy", (dialog, which) -> {
                    Toast.makeText(this, "Order Placed Successfully!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadWatchlist() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("watchlist")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    watchlist.clear();
                    for (QueryDocumentSnapshot doc : value) {
                        watchlist.add(doc.toObject(Stock.class));
                    }
                    watchlistAdapter.notifyDataSetChanged();
                });
    }

    private void showWatchlistOptionsDialog(Stock stock) {
        String[] options = {"Buy", "Remove from Watchlist"};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(stock.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Extract price from string like "$175.20"
                        String priceStr = stock.getPrice().replace("$", "").replace("₹", "").trim();
                        double price = Double.parseDouble(priceStr);
                        showTradeDialog(stock.getSymbol(), price);
                    } else if (which == 1) {
                        removeFromWatchlist(stock);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void removeFromWatchlist(Stock stock) {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("watchlist")
                .document(stock.getSymbol())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, stock.getName() + " removed", Toast.LENGTH_SHORT).show();
                });
    }
}