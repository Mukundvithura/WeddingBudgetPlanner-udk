package com.example.weddingbudget;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.weddingbudget.databinding.ItemExpenseBinding;

import java.text.NumberFormat;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private final List<ExpenseItem> items;
    private final NumberFormat format;

    public ExpenseAdapter(List<ExpenseItem> items, NumberFormat format) {
        this.items = items;
        this.format = format;
    }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        final ItemExpenseBinding binding;

        public ExpenseViewHolder(ItemExpenseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemExpenseBinding binding = ItemExpenseBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ExpenseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        ExpenseItem item = items.get(position);
        holder.binding.colorDot.setBackgroundColor(item.color);
        holder.binding.tvName.setText(item.name);
        holder.binding.tvAmount.setText("₹" + format.format(item.amount));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
