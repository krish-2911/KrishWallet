package com.example.krishwallet.ui.records;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.krishwallet.R;
import com.example.krishwallet.data.entities.Record;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class RecordAdapter extends ListAdapter<Record, RecordAdapter.RecordViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Record record);
    }

    private OnItemClickListener onItemClickListener;

    public RecordAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    private static final DiffUtil.ItemCallback<Record> DIFF_CALLBACK = new DiffUtil.ItemCallback<Record>() {
        @Override
        public boolean areItemsTheSame(@NonNull Record oldItem, @NonNull Record newItem) {
            return oldItem.id == newItem.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Record oldItem, @NonNull Record newItem) {
            return oldItem.type.equals(newItem.type)
                    && oldItem.accountName.equals(newItem.accountName)
                    && oldItem.amount == newItem.amount
                    && oldItem.currency.equals(newItem.currency)
                    && oldItem.category.equals(newItem.category)
                    && oldItem.datetime.equals(newItem.datetime);
        }
    };

    @NonNull
    @Override
    public RecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_record, parent, false);
        return new RecordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecordViewHolder holder, int position) {
        Record record = getItem(position);
        
        holder.tvType.setText(record.type);
        holder.tvAccountName.setText(record.accountName);
        holder.tvCategory.setText(record.category);
        
        // Format amount with currency
        String amountText = record.currency + String.format("%.2f", record.amount);
        holder.tvAmount.setText(amountText);
        
        // Set color based on record type (Income = Green, Expense = Red)
        if ("Income".equalsIgnoreCase(record.type)) {
            holder.tvAmount.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.green_income));
            holder.tvType.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.green_income));
        } else if ("Expense".equalsIgnoreCase(record.type)) {
            holder.tvAmount.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.red_expense));
            holder.tvType.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.red_expense));
        } else {
            // Default color for other types
            holder.tvAmount.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.orange_on_secondary));
            holder.tvType.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.black));
        }
        
        // Format date and time
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String dateTimeText = dateFormat.format(record.datetime) + " " + timeFormat.format(record.datetime);
        holder.tvDateTime.setText(dateTimeText);

        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) onItemClickListener.onItemClick(record);
        });
    }

    public Record getRecordAt(int position) {
        return getItem(position);
    }

    static class RecordViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvAccountName, tvCategory, tvAmount, tvDateTime;
        
        RecordViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvType);
            tvAccountName = itemView.findViewById(R.id.tvAccountName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
        }
    }
}
