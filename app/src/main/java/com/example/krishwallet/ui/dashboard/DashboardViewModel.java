package com.example.krishwallet.ui.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.krishwallet.data.entities.Account;
import com.example.krishwallet.data.entities.Record;
import com.example.krishwallet.data.repository.AccountRepository;
import com.example.krishwallet.data.repository.RecordRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardViewModel extends ViewModel {

    private AccountRepository accountRepository;
    private RecordRepository recordRepository;
    private long currentUserId;
    
    private MutableLiveData<String> totalBalanceText = new MutableLiveData<>();
    private MutableLiveData<String> totalIncomeText = new MutableLiveData<>();
    private MutableLiveData<String> totalExpenseText = new MutableLiveData<>();

    public DashboardViewModel(AccountRepository accountRepository, RecordRepository recordRepository, long userId) {
        this.accountRepository = accountRepository;
        this.recordRepository = recordRepository;
        this.currentUserId = userId;
        
        // Observe accounts and records to calculate totals
        accountRepository.getAllAccounts(userId).observeForever(this::calculateTotalBalance);
        recordRepository.getAllRecords(userId).observeForever(this::calculateIncomeExpenseTotals);
    }

    private void calculateTotalBalance(List<Account> accounts) {
        if (accounts == null || accounts.isEmpty()) {
            totalBalanceText.setValue("Total Balance: No accounts");
            return;
        }

        // Group balances by currency
        Map<String, Double> currencyTotals = new HashMap<>();
        for (Account account : accounts) {
            String currency = account.currencySymbol;
            currencyTotals.put(currency, currencyTotals.getOrDefault(currency, 0.0) + account.balance);
        }

        // Build display text
        StringBuilder balanceText = new StringBuilder("Total Balance: ");
        boolean first = true;
        for (Map.Entry<String, Double> entry : currencyTotals.entrySet()) {
            if (!first) balanceText.append(", ");
            balanceText.append(entry.getKey()).append(String.format("%.2f", entry.getValue()));
            first = false;
        }
        
        totalBalanceText.setValue(balanceText.toString());
    }

    private void calculateIncomeExpenseTotals(List<Record> records) {
        if (records == null || records.isEmpty()) {
            totalIncomeText.setValue("Total Income: No records");
            totalExpenseText.setValue("Total Expense: No records");
            return;
        }

        // Group income and expense by currency
        Map<String, Double> incomeByCurrency = new HashMap<>();
        Map<String, Double> expenseByCurrency = new HashMap<>();

        for (Record record : records) {
            String currency = record.currency;
            if ("Income".equalsIgnoreCase(record.type)) {
                incomeByCurrency.put(currency, incomeByCurrency.getOrDefault(currency, 0.0) + record.amount);
            } else if ("Expense".equalsIgnoreCase(record.type)) {
                expenseByCurrency.put(currency, expenseByCurrency.getOrDefault(currency, 0.0) + record.amount);
            }
        }

        // Build income display text
        StringBuilder incomeText = new StringBuilder("Total Income: ");
        if (incomeByCurrency.isEmpty()) {
            incomeText.append("No income");
        } else {
            boolean first = true;
            for (Map.Entry<String, Double> entry : incomeByCurrency.entrySet()) {
                if (!first) incomeText.append(", ");
                incomeText.append(entry.getKey()).append(String.format("%.2f", entry.getValue()));
                first = false;
            }
        }
        totalIncomeText.setValue(incomeText.toString());

        // Build expense display text
        StringBuilder expenseText = new StringBuilder("Total Expense: ");
        if (expenseByCurrency.isEmpty()) {
            expenseText.append("No expenses");
        } else {
            boolean first = true;
            for (Map.Entry<String, Double> entry : expenseByCurrency.entrySet()) {
                if (!first) expenseText.append(", ");
                expenseText.append(entry.getKey()).append(String.format("%.2f", entry.getValue()));
                first = false;
            }
        }
        totalExpenseText.setValue(expenseText.toString());
    }

    public LiveData<String> getTotalBalanceText() {
        return totalBalanceText;
    }

    public LiveData<String> getTotalIncomeText() {
        return totalIncomeText;
    }

    public LiveData<String> getTotalExpenseText() {
        return totalExpenseText;
    }
}
