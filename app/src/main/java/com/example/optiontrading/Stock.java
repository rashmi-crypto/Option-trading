package com.example.optiontrading;

public class Stock {
    private String name;
    private String symbol;
    private String price;

    public Stock() {} // Required for Firestore

    public Stock(String name, String symbol, String price) {
        this.name = name;
        this.symbol = symbol;
        this.price = price;
    }

    public String getName() { return name; }
    public String getSymbol() { return symbol; }
    public String getPrice() { return price; }
}