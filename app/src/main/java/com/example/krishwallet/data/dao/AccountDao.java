package com.example.krishwallet.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.krishwallet.data.entities.Account;

import java.util.List;

@Dao
public interface AccountDao {
    @Insert
    long insert(Account account);

    @Update
    int update(Account account);

    @Delete
    int delete(Account account);

    @Query("SELECT * FROM accounts WHERE userId = :userId ORDER BY name ASC")
    LiveData<List<Account>> getAllAccounts(long userId);

    @Query("SELECT * FROM accounts WHERE userId = :userId ORDER BY name ASC")
    List<Account> getAllAccountsSync(long userId);

    @Query("UPDATE accounts SET balance = balance + :delta WHERE id = :accountId")
    void updateBalanceDelta(long accountId, double delta);
}


