package com.example.weddingbudget;

public class ExpenseItem {
    public final String name;
    public final long amount;
    public final int color;

    public ExpenseItem(String name, long amount, int color) {
        this.name = name;
        this.amount = amount;
        this.color = color;
    }
}
