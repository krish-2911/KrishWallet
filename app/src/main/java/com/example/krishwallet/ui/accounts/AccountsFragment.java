package com.example.krishwallet.ui.accounts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.krishwallet.databinding.FragmentAccountsBinding;
import com.example.krishwallet.data.entities.Account;
import com.example.krishwallet.utils.UserSessionManager;
import com.google.android.material.snackbar.Snackbar;

public class AccountsFragment extends Fragment {

    private FragmentAccountsBinding binding;
    private AccountViewModel viewModel;
    private AccountAdapter adapter;
    private UserSessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAccountsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize session manager and create user-specific ViewModel
        sessionManager = new UserSessionManager(requireContext());
        long currentUserId = sessionManager.getCurrentUserId();
        
        // Create a new ViewModel instance for this user
        viewModel = new AccountViewModel(requireActivity().getApplication());

        adapter = new AccountAdapter();
        adapter.setOnItemClickListener(account -> {
            AddEditAccountDialogFragment dialog = new AddEditAccountDialogFragment();
            Bundle args = new Bundle();
            args.putSerializable("account", account);
            dialog.setArguments(args);
            dialog.show(getParentFragmentManager(), "AddEditAccountDialog");
        });
        binding.recyclerAccounts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerAccounts.setAdapter(adapter);

        viewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> adapter.submitList(accounts));

        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Account account = adapter.getAccountAt(position);
                viewModel.deleteAccount(account);
                Snackbar.make(binding.getRoot(), "Account deleted", Snackbar.LENGTH_LONG)
                        .setAction("Undo", v -> viewModel.addAccount(account.name, account.currencyCode, account.currencySymbol, account.type, account.initialAmount))
                        .show();
            }
        };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.recyclerAccounts);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}


