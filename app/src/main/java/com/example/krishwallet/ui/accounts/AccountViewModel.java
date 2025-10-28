package com.example.krishwallet.ui.accounts;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.krishwallet.data.entities.Account;
import com.example.krishwallet.data.repository.AccountRepository;
import com.example.krishwallet.utils.UserSessionManager;

import java.util.List;

public class AccountViewModel extends AndroidViewModel {
    private final AccountRepository repository;
    private final LiveData<List<Account>> allAccounts;
    private final UserSessionManager sessionManager;

    public AccountViewModel(@NonNull Application application) {
        super(application);
        repository = new AccountRepository(application.getApplicationContext());
        sessionManager = new UserSessionManager(application.getApplicationContext());
        long currentUserId = sessionManager.getCurrentUserId();
        allAccounts = repository.getAllAccounts(currentUserId);
    }

    public LiveData<List<Account>> getAllAccounts() {
        return allAccounts;
    }

    public void addAccount(String name, String currencyCode, String currencySymbol, String type, double initialAmount) {
        long currentUserId = sessionManager.getCurrentUserId();
        Account account = new Account(currentUserId, name, currencyCode, currencySymbol, type, initialAmount, initialAmount);
        repository.insert(account);
    }

    public void updateAccount(Account account) {
        repository.update(account);
    }

    public void deleteAccount(Account account) {
        repository.delete(account);
    }
}


