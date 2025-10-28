package com.example.krishwallet.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.krishwallet.R;
import com.example.krishwallet.data.repository.AccountRepository;
import com.example.krishwallet.data.repository.RecordRepository;
import com.example.krishwallet.data.repository.AuthRepository;
import com.example.krishwallet.databinding.FragmentDashboardBinding;
import com.example.krishwallet.ui.accounts.AddEditAccountDialogFragment;
import com.example.krishwallet.ui.records.AddEditRecordDialogFragment;
import com.example.krishwallet.utils.UserSessionManager;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private boolean isFabExpanded = false;
    private DashboardViewModel viewModel;
    private AuthRepository authRepository;
    private UserSessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel and AuthRepository
        AccountRepository accountRepository = new AccountRepository(requireContext());
        RecordRepository recordRepository = new RecordRepository(requireContext());
        authRepository = new AuthRepository(requireContext());
        sessionManager = new UserSessionManager(requireContext());
        
        // Get current user ID and initialize ViewModel
        long currentUserId = sessionManager.getCurrentUserId();
        viewModel = new DashboardViewModel(accountRepository, recordRepository, currentUserId);

        // Load current logged-in user name
        loadCurrentUserName();

        // Observe summary data
        viewModel.getTotalBalanceText().observe(getViewLifecycleOwner(), 
            text -> binding.tvTotalBalance.setText(text));
        viewModel.getTotalIncomeText().observe(getViewLifecycleOwner(), 
            text -> binding.tvTotalIncome.setText(text));
        viewModel.getTotalExpenseText().observe(getViewLifecycleOwner(), 
            text -> binding.tvTotalExpense.setText(text));

        binding.cardAccounts.setOnClickListener(v -> navigate(R.id.action_dashboard_to_accounts));
        binding.cardRecords.setOnClickListener(v -> navigate(R.id.action_dashboard_to_records));
        binding.btnLogout.setOnClickListener(v -> performLogout());

        // Main FAB click to expand/collapse
        binding.fabMain.setOnClickListener(v -> toggleFabMenu());

        // Add Account FAB
        binding.fabAddAccount.setOnClickListener(v -> {
            new AddEditAccountDialogFragment().show(getParentFragmentManager(), "AddEditAccountDialog");
            collapseFabMenu();
        });

        // Add Record FAB
        binding.fabAddRecord.setOnClickListener(v -> {
            new AddEditRecordDialogFragment().show(getParentFragmentManager(), "AddEditRecordDialog");
            collapseFabMenu();
        });
    }

    private void toggleFabMenu() {
        if (isFabExpanded) {
            collapseFabMenu();
        } else {
            expandFabMenu();
        }
    }

    private void expandFabMenu() {
        isFabExpanded = true;
        binding.fabMain.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);

        // Show FABs
        binding.fabAddAccount.setVisibility(View.VISIBLE);
        binding.fabAddRecord.setVisibility(View.VISIBLE);
        binding.labelAddAccount.setVisibility(View.VISIBLE);
        binding.labelAddRecord.setVisibility(View.VISIBLE);

        // Animate FABs
        binding.fabAddAccount.setScaleX(0f);
        binding.fabAddAccount.setScaleY(0f);
        binding.fabAddAccount.setAlpha(0f);
        binding.fabAddAccount.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(200)
                .start();

        binding.fabAddRecord.setScaleX(0f);
        binding.fabAddRecord.setScaleY(0f);
        binding.fabAddRecord.setAlpha(0f);
        binding.fabAddRecord.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(200)
                .setStartDelay(100)
                .start();

        // Animate labels
        binding.labelAddAccount.setScaleX(0f);
        binding.labelAddAccount.setScaleY(0f);
        binding.labelAddAccount.setAlpha(0f);
        binding.labelAddAccount.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(200)
                .setStartDelay(50)
                .start();

        binding.labelAddRecord.setScaleX(0f);
        binding.labelAddRecord.setScaleY(0f);
        binding.labelAddRecord.setAlpha(0f);
        binding.labelAddRecord.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(200)
                .setStartDelay(150)
                .start();
    }

    private void collapseFabMenu() {
        isFabExpanded = false;
        binding.fabMain.setImageResource(android.R.drawable.ic_input_add);

        // Animate FABs disappearing
        binding.fabAddAccount.animate()
                .scaleX(0f)
                .scaleY(0f)
                .alpha(0f)
                .setDuration(200)
                .withEndAction(() -> {
                    binding.fabAddAccount.setVisibility(View.GONE);
                    binding.fabAddAccount.setScaleX(1f);
                    binding.fabAddAccount.setScaleY(1f);
                    binding.fabAddAccount.setAlpha(1f);
                })
                .start();

        binding.fabAddRecord.animate()
                .scaleX(0f)
                .scaleY(0f)
                .alpha(0f)
                .setDuration(200)
                .setStartDelay(50)
                .withEndAction(() -> {
                    binding.fabAddRecord.setVisibility(View.GONE);
                    binding.fabAddRecord.setScaleX(1f);
                    binding.fabAddRecord.setScaleY(1f);
                    binding.fabAddRecord.setAlpha(1f);
                })
                .start();

        // Animate labels disappearing
        binding.labelAddAccount.animate()
                .scaleX(0f)
                .scaleY(0f)
                .alpha(0f)
                .setDuration(200)
                .setStartDelay(25)
                .withEndAction(() -> {
                    binding.labelAddAccount.setVisibility(View.GONE);
                    binding.labelAddAccount.setScaleX(1f);
                    binding.labelAddAccount.setScaleY(1f);
                    binding.labelAddAccount.setAlpha(1f);
                })
                .start();

        binding.labelAddRecord.animate()
                .scaleX(0f)
                .scaleY(0f)
                .alpha(0f)
                .setDuration(200)
                .setStartDelay(75)
                .withEndAction(() -> {
                    binding.labelAddRecord.setVisibility(View.GONE);
                    binding.labelAddRecord.setScaleX(1f);
                    binding.labelAddRecord.setScaleY(1f);
                    binding.labelAddRecord.setAlpha(1f);
                })
                .start();
    }

    private void loadCurrentUserName() {
        // Get current logged-in user name from session
        String userName = sessionManager.getCurrentUserName();
        binding.username.setText(userName);
    }

    private void performLogout() {
        // Clear user session
        sessionManager.logoutUser();
        
        // Navigate back to login screen
        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.action_dashboardFragment_to_loginFragment);
    }

    private void navigate(int actionId) {
        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(actionId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}