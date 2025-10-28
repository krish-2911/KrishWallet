package com.example.krishwallet.ui.accounts;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.krishwallet.R;
import com.example.krishwallet.data.entities.Account;

public class AccountAdapter extends ListAdapter<Account, AccountAdapter.AccountViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Account account);
    }

    private OnItemClickListener onItemClickListener;

    public AccountAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    private static final DiffUtil.ItemCallback<Account> DIFF_CALLBACK = new DiffUtil.ItemCallback<Account>() {
        @Override
        public boolean areItemsTheSame(@NonNull Account oldItem, @NonNull Account newItem) {
            return oldItem.id == newItem.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Account oldItem, @NonNull Account newItem) {
            return oldItem.name.equals(newItem.name)
                    && oldItem.type.equals(newItem.type)
                    && oldItem.currencyCode.equals(newItem.currencyCode)
                    && oldItem.currencySymbol.equals(newItem.currencySymbol)
                    && oldItem.balance == newItem.balance;
        }
    };

    @NonNull
    @Override
    public AccountViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_account, parent, false);
        return new AccountViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AccountViewHolder holder, int position) {
        Account account = getItem(position);
        holder.tvName.setText(account.name);
        holder.tvType.setText(account.type);
        holder.tvCurrency.setText(account.currencyCode + " (" + account.currencySymbol + ")");
        holder.tvBalance.setText(account.currencySymbol + String.format("%.2f", account.balance));

        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) onItemClickListener.onItemClick(account);
        });
    }

    public Account getAccountAt(int position) {
        return getItem(position);
    }

    static class AccountViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvType, tvCurrency, tvBalance;
        AccountViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvType = itemView.findViewById(R.id.tvType);
            tvCurrency = itemView.findViewById(R.id.tvCurrency);
            tvBalance = itemView.findViewById(R.id.tvBalance);
        }
    }
}


