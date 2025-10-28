package com.example.krishwallet.ui.records;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.appcompat.app.AlertDialog;

import com.example.krishwallet.R;
import com.example.krishwallet.databinding.DialogAddEditRecordBinding;
import com.example.krishwallet.data.entities.Account;
import com.example.krishwallet.data.entities.Record;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;

public class AddEditRecordDialogFragment extends DialogFragment {

    private DialogAddEditRecordBinding binding;
    private RecordViewModel recordViewModel;
    private Record editingRecord;
    private List<Account> accounts = new ArrayList<>();
    private Account selectedAccount;
    private Date selectedDateTime = new Date();

    // Category support
    private ArrayAdapter<String> categoryAdapter;
    private final List<String> categoryList = new ArrayList<>();
    private static final String PREFS_CATEGORIES = "categories_prefs";
    private static final String KEY_CUSTOM_CATEGORIES = "custom_categories";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogAddEditRecordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recordViewModel = new RecordViewModel(requireActivity().getApplication());

        setupSpinners();
        setupClickListeners();
        setupObservers();

        if (getArguments() != null && getArguments().containsKey("record")) {
            editingRecord = (Record) getArguments().getSerializable("record");
            if (editingRecord != null) {
                binding.dialogTitle.setText("Edit Record");
                populateFields();
            }
        }
    }

    private void setupSpinners() {
        // Setup account spinner
        recordViewModel.getAllAccounts().observe(this, accountList -> {
            accounts.clear();
            accounts.addAll(accountList);
            
            List<String> accountNames = new ArrayList<>();
            for (Account account : accounts) {
                accountNames.add(account.name);
            }
            
            ArrayAdapter<String> accountAdapter = new ArrayAdapter<>(requireContext(), 
                android.R.layout.simple_list_item_1, accountNames);
            binding.etAccount.setAdapter(accountAdapter);
            
            // Enable dropdown functionality
            binding.etAccount.setThreshold(0); // Show suggestions immediately
            binding.etAccount.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    binding.etAccount.showDropDown();
                }
            });
        });

        // Setup category spinner (predefined + custom + Add Category…)
        refreshCategoryAdapter();
        binding.etCategory.setThreshold(0);
        binding.etCategory.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                binding.etCategory.showDropDown();
            }
        });
    }

    private void setupClickListeners() {
        // Account selection listener
        binding.etAccount.setOnItemClickListener((parent, view, position, id) -> {
            if (position < accounts.size()) {
                selectedAccount = accounts.get(position);
                binding.etCurrency.setText(selectedAccount.currencySymbol);
            }
        });

        // Also handle when user clicks on the account field
        binding.etAccount.setOnClickListener(v -> {
            if (binding.etAccount.getAdapter() != null) {
                binding.etAccount.showDropDown();
            }
        });

        // Category field click listener
        binding.etCategory.setOnClickListener(v -> {
            if (binding.etCategory.getAdapter() != null) {
                binding.etCategory.showDropDown();
            }
        });

        // Category selection handler (including Add Category…)
        binding.etCategory.setOnItemClickListener((parent, view1, position, id1) -> {
            if (position >= 0 && position < categoryList.size()) {
                String selected = categoryList.get(position);
                if ("Add Category…".equals(selected)) {
                    showAddCategoryDialog();
                } else {
                    binding.etCategory.setText(selected, false);
                }
            }
        });

        binding.btnDate.setOnClickListener(v -> showDatePicker());
        binding.btnTime.setOnClickListener(v -> showTimePicker());
        binding.btnCancel.setOnClickListener(v -> dismiss());
        binding.btnSave.setOnClickListener(v -> onSave());
    }

    private void setupObservers() {
        // Observe accounts for currency updates
        recordViewModel.getAllAccounts().observe(this, accountList -> {
            if (selectedAccount != null) {
                for (Account account : accountList) {
                    if (account.id == selectedAccount.id) {
                        selectedAccount = account;
                        binding.etCurrency.setText(selectedAccount.currencySymbol);
                        break;
                    }
                }
            }
        });
    }

    private void populateFields() {
        if (editingRecord != null) {
            // Set transaction type
            if (editingRecord.type.equals("Expense")) {
                binding.radioExpense.setChecked(true);
            } else {
                binding.radioIncome.setChecked(true);
            }

            // Set account
            binding.etAccount.setText(editingRecord.accountName, false);
            selectedAccount = findAccountByName(editingRecord.accountName);

            // Set amount and currency
            binding.etAmount.setText(String.valueOf(editingRecord.amount));
            binding.etCurrency.setText(editingRecord.currency);

            // Set category
            binding.etCategory.setText(editingRecord.category, false);

            // Set date and time
            selectedDateTime = editingRecord.datetime;
            updateDateTimeButtons();
        }
    }

    private Account findAccountByName(String accountName) {
        for (Account account : accounts) {
            if (account.name.equals(accountName)) {
                return account;
            }
        }
        return null;
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(selectedDateTime);
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
            (view, year, month, dayOfMonth) -> {
                Calendar newCalendar = Calendar.getInstance();
                newCalendar.set(year, month, dayOfMonth);
                newCalendar.set(Calendar.HOUR_OF_DAY, selectedDateTime.getHours());
                newCalendar.set(Calendar.MINUTE, selectedDateTime.getMinutes());
                selectedDateTime = newCalendar.getTime();
                updateDateTimeButtons();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(selectedDateTime);
        
        TimePickerDialog timePickerDialog = new TimePickerDialog(requireContext(),
            (view, hourOfDay, minute) -> {
                Calendar newCalendar = Calendar.getInstance();
                newCalendar.setTime(selectedDateTime);
                newCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                newCalendar.set(Calendar.MINUTE, minute);
                selectedDateTime = newCalendar.getTime();
                updateDateTimeButtons();
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        );
        timePickerDialog.show();
    }

    private void updateDateTimeButtons() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        
        binding.btnDate.setText(dateFormat.format(selectedDateTime));
        binding.btnTime.setText(timeFormat.format(selectedDateTime));
    }

    private void refreshCategoryAdapter() {
        categoryList.clear();
        categoryList.addAll(Arrays.asList(getResources().getStringArray(R.array.record_categories)));
        // Merge custom categories
        Set<String> custom = getCustomCategories();
        for (String c : custom) {
            if (!categoryList.contains(c)) categoryList.add(c);
        }
        // Append Add Category… item
        if (!categoryList.contains("Add Category…")) {
            categoryList.add("Add Category…");
        }

        if (categoryAdapter == null) {
            categoryAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, categoryList);
            binding.etCategory.setAdapter(categoryAdapter);
        } else {
            categoryAdapter.clear();
            categoryAdapter.addAll(categoryList);
            categoryAdapter.notifyDataSetChanged();
        }
    }

    private Set<String> getCustomCategories() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_CATEGORIES, Context.MODE_PRIVATE);
        Set<String> stored = prefs.getStringSet(KEY_CUSTOM_CATEGORIES, new HashSet<>());
        return new HashSet<>(stored); // defensive copy
    }

    private void addCustomCategory(String category) {
        if (TextUtils.isEmpty(category)) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_CATEGORIES, Context.MODE_PRIVATE);
        Set<String> current = getCustomCategories();
        current.add(category);
        prefs.edit().putStringSet(KEY_CUSTOM_CATEGORIES, current).apply();
    }

    private void showAddCategoryDialog() {
        final EditText input = new EditText(requireContext());
        input.setHint("Enter category name");
        new AlertDialog.Builder(requireContext())
                .setTitle("Add Category")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newCat = String.valueOf(input.getText()).trim();
                    if (TextUtils.isEmpty(newCat)) {
                        Toast.makeText(requireContext(), "Category cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // Avoid duplicates with case-insensitive check
                    for (String c : categoryList) {
                        if (c.equalsIgnoreCase(newCat)) {
                            binding.etCategory.setText(c, false);
                            return;
                        }
                    }
                    addCustomCategory(newCat);
                    refreshCategoryAdapter();
                    binding.etCategory.setText(newCat, false);
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void onSave() {
        // Validate inputs
        if (selectedAccount == null) {
            Toast.makeText(requireContext(), "Please select an account", Toast.LENGTH_SHORT).show();
            return;
        }

        String amountStr = binding.etAmount.getText().toString().trim();
        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(requireContext(), "Please enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        String category = binding.etCategory.getText().toString().trim();
        if (TextUtils.isEmpty(category)) {
            Toast.makeText(requireContext(), "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount <= 0) {
            Toast.makeText(requireContext(), "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get transaction type
        String type = binding.radioExpense.isChecked() ? "Expense" : "Income";

        if (editingRecord == null) {
            // Add new record
            recordViewModel.addRecord(type, selectedAccount.id, selectedAccount.name, 
                amount, selectedAccount.currencySymbol, category, selectedDateTime);
        } else {
            // Update existing record
            editingRecord.type = type;
            editingRecord.accountId = selectedAccount.id;
            editingRecord.accountName = selectedAccount.name;
            editingRecord.amount = amount;
            editingRecord.currency = selectedAccount.currencySymbol;
            editingRecord.category = category;
            editingRecord.datetime = selectedDateTime;
            recordViewModel.updateRecord(editingRecord);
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
