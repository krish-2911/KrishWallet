package com.example.krishwallet.ui.accounts;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.krishwallet.R;
import com.example.krishwallet.databinding.DialogAddEditAccountBinding;
import android.widget.ArrayAdapter;

public class AddEditAccountDialogFragment extends DialogFragment {

    private DialogAddEditAccountBinding binding;
    private AccountViewModel accountViewModel;
    private com.example.krishwallet.data.entities.Account editingAccount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogAddEditAccountBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        accountViewModel = new AccountViewModel(requireActivity().getApplication());

        String[] currencies = getResources().getStringArray(R.array.currencies);
        String[] types = getResources().getStringArray(R.array.account_types);
        ArrayAdapter<String> currencyAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, currencies);
        binding.etCurrency.setAdapter(currencyAdapter);
        binding.etCurrency.setOnClickListener(v -> binding.etCurrency.showDropDown());
        binding.etCurrency.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) binding.etCurrency.showDropDown(); });
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, types);
        binding.etType.setAdapter(typeAdapter);
        binding.etType.setOnClickListener(v -> binding.etType.showDropDown());
        binding.etType.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) binding.etType.showDropDown(); });

        binding.btnCancel.setOnClickListener(v -> dismiss());
        binding.btnSave.setOnClickListener(v -> onSave());

        if (getArguments() != null && getArguments().containsKey("account")) {
            editingAccount = (com.example.krishwallet.data.entities.Account) getArguments().getSerializable("account");
            if (editingAccount != null) {
                binding.dialogTitle.setText("Edit Account");
                binding.etName.setText(editingAccount.name);
                binding.etCurrency.setText(editingAccount.currencyCode + " " + editingAccount.currencySymbol, false);
                binding.etType.setText(editingAccount.type, false);
                binding.etInitial.setText(String.valueOf(editingAccount.balance));
            }
        }
    }

    private void onSave() {
        String name = String.valueOf(binding.etName.getText()).trim();
        String currencyItem = String.valueOf(binding.etCurrency.getText()).trim();
        String type = String.valueOf(binding.etType.getText()).trim();
        String initialStr = String.valueOf(binding.etInitial.getText()).trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(currencyItem) || TextUtils.isEmpty(type) || TextUtils.isEmpty(initialStr)) {
            return;
        }

        double initial = 0.0;
        try { initial = Double.parseDouble(initialStr); } catch (NumberFormatException ignored) {}

        String[] parts = currencyItem.split(" ");
        String code = parts.length > 0 ? parts[0] : "USD";
        String symbol = parts.length > 1 ? parts[1] : "$";

        if (editingAccount == null) {
            accountViewModel.addAccount(name, code, symbol, type, initial);
        } else {
            editingAccount.name = name;
            editingAccount.currencyCode = code;
            editingAccount.currencySymbol = symbol;
            editingAccount.type = type;
            editingAccount.initialAmount = initial;
            editingAccount.balance = initial;
            accountViewModel.updateAccount(editingAccount);
        }

        Animation pulse = new AlphaAnimation(0.3f, 1f);
        pulse.setDuration(200);
        binding.btnSave.startAnimation(pulse);
        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }
}


