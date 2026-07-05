package com.example.optiontrading;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class StockAdapter extends RecyclerView.Adapter<StockAdapter.StockViewHolder> {

    private List<Stock> stockList;
    private OnStockClickListener listener;

    public interface OnStockClickListener {
        void onStockClick(Stock stock);
    }

    public StockAdapter(List<Stock> stockList, OnStockClickListener listener) {
        this.stockList = stockList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StockViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stock, parent, false);
        return new StockViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StockViewHolder holder, int position) {
        Stock stock = stockList.get(position);
        holder.textViewName.setText(stock.getName());
        holder.textViewSymbol.setText(stock.getSymbol());
        holder.textViewPrice.setText(stock.getPrice());
        holder.itemView.setOnClickListener(v -> listener.onStockClick(stock));
    }

    @Override
    public int getItemCount() {
        return stockList.size();
    }

    static class StockViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName, textViewSymbol, textViewPrice;

        public StockViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewStockName);
            textViewSymbol = itemView.findViewById(R.id.textViewStockSymbol);
            textViewPrice = itemView.findViewById(R.id.textViewStockPrice);
        }
    }
}