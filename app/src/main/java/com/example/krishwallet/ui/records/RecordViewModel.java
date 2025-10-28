package com.example.krishwallet.ui.records;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.krishwallet.data.entities.Account;
import com.example.krishwallet.data.entities.Record;
import com.example.krishwallet.data.repository.AccountRepository;
import com.example.krishwallet.data.repository.RecordRepository;
import com.example.krishwallet.utils.UserSessionManager;

import java.util.Date;
import java.util.List;

public class RecordViewModel extends AndroidViewModel {
    private final RecordRepository recordRepository;
    private final AccountRepository accountRepository;
    private final LiveData<List<Record>> allRecords;
    private final LiveData<List<Account>> allAccounts;
    private final UserSessionManager sessionManager;

    public RecordViewModel(@NonNull Application application) {
        super(application);
        recordRepository = new RecordRepository(application.getApplicationContext());
        accountRepository = new AccountRepository(application.getApplicationContext());
        sessionManager = new UserSessionManager(application.getApplicationContext());
        long currentUserId = sessionManager.getCurrentUserId();
        allRecords = recordRepository.getAllRecords(currentUserId);
        allAccounts = accountRepository.getAllAccounts(currentUserId);
    }

    public LiveData<List<Record>> getAllRecords() {
        return allRecords;
    }

    public LiveData<List<Account>> getAllAccounts() {
        return allAccounts;
    }

    public LiveData<List<String>> getAllCategories() {
        long currentUserId = sessionManager.getCurrentUserId();
        return recordRepository.getAllCategories(currentUserId);
    }

    public void addRecord(String type, long accountId, String accountName, double amount, 
                         String currency, String category, Date datetime) {
        long currentUserId = sessionManager.getCurrentUserId();
        Record record = new Record(currentUserId, type, accountId, accountName, amount, currency, category, datetime);
        recordRepository.insert(record);
        
        // Update account balance
        updateAccountBalance(accountId, type, amount);
    }

    public void updateRecord(Record record) {
        recordRepository.updateWithBalanceDelta(record);
    }

    public void deleteRecord(Record record) {
        // Reverse the balance change before deleting
        String reverseType = record.type.equals("Expense") ? "Income" : "Expense";
        updateAccountBalance(record.accountId, reverseType, record.amount);
        recordRepository.delete(record);
    }

    private void updateAccountBalance(long accountId, String type, double amount) {
        // Update account balance in a background thread
        new Thread(() -> {
            // Get current accounts from the repository
            long currentUserId = sessionManager.getCurrentUserId();
            List<Account> accounts = accountRepository.getAllAccountsSync(currentUserId);
            for (Account account : accounts) {
                if (account.id == accountId) {
                    if (type.equals("Expense")) {
                        account.balance -= amount;
                    } else {
                        account.balance += amount;
                    }
                    accountRepository.update(account);
                    break;
                }
            }
        }).start();
    }
}
