package com.example.krishwallet.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.krishwallet.data.dao.AccountDao;
import com.example.krishwallet.data.database.AppDatabase;
import com.example.krishwallet.data.entities.Account;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AccountRepository {
    private final AccountDao accountDao;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    public AccountRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.accountDao = db.accountDao();
    }

    public LiveData<List<Account>> getAllAccounts(long userId) {
        return accountDao.getAllAccounts(userId);
    }

    public List<Account> getAllAccountsSync(long userId) {
        return accountDao.getAllAccountsSync(userId);
    }

    public void insert(Account account) {
        ioExecutor.execute(() -> accountDao.insert(account));
    }

    public void update(Account account) {
        ioExecutor.execute(() -> accountDao.update(account));
    }

    public void delete(Account account) {
        ioExecutor.execute(() -> accountDao.delete(account));
    }
}


