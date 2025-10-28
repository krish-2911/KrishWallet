package com.example.krishwallet.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.krishwallet.data.dao.RecordDao;
import com.example.krishwallet.data.dao.AccountDao;
import com.example.krishwallet.data.database.AppDatabase;
import com.example.krishwallet.data.entities.Record;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RecordRepository {
    private final RecordDao recordDao;
    private final AccountDao accountDao;
    private final AppDatabase db;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    public RecordRepository(Context context) {
        db = AppDatabase.getInstance(context);
        this.recordDao = db.recordDao();
        this.accountDao = db.accountDao();
    }

    public LiveData<List<Record>> getAllRecords(long userId) {
        return recordDao.getAllRecords(userId);
    }

    public LiveData<List<Record>> getRecordsByAccount(long userId, long accountId) {
        return recordDao.getRecordsByAccount(userId, accountId);
    }

    public LiveData<List<Record>> getRecordsByType(long userId, String type) {
        return recordDao.getRecordsByType(userId, type);
    }

    public LiveData<List<Record>> getRecordsByCategory(long userId, String category) {
        return recordDao.getRecordsByCategory(userId, category);
    }

    public LiveData<List<String>> getAllCategories(long userId) {
        return recordDao.getAllCategories(userId);
    }

    public void insert(Record record) {
        ioExecutor.execute(() -> recordDao.insert(record));
    }

    public void update(Record record) {
        ioExecutor.execute(() -> recordDao.update(record));
    }

    public void delete(Record record) {
        ioExecutor.execute(() -> recordDao.delete(record));
    }

    public void updateWithBalanceDelta(Record newRecord) {
        ioExecutor.execute(() -> {
            db.runInTransaction(() -> {
                Record old = recordDao.getByIdSync(newRecord.id);
                if (old == null) {
                    recordDao.update(newRecord);
                    return;
                }

                // If account changed: revert old effect, apply new effect
                if (old.accountId != newRecord.accountId) {
                    double revertDelta = old.type.equals("Expense") ? old.amount : -old.amount;
                    accountDao.updateBalanceDelta(old.accountId, revertDelta);

                    double applyDelta = newRecord.type.equals("Expense") ? -newRecord.amount : newRecord.amount;
                    accountDao.updateBalanceDelta(newRecord.accountId, applyDelta);
                } else {
                    // Same account: apply only the difference
                    double delta;
                    if (old.type.equals(newRecord.type)) {
                        // Expense: increase expense reduces balance; delta = old - new
                        // Income: delta = new - old
                        if (newRecord.type.equals("Expense")) {
                            delta = old.amount - newRecord.amount; // positive increases balance back, negative reduces more
                        } else {
                            delta = newRecord.amount - old.amount;
                        }
                    } else {
                        // Type changed: revert old, apply new
                        double revert = old.type.equals("Expense") ? old.amount : -old.amount;
                        double apply = newRecord.type.equals("Expense") ? -newRecord.amount : newRecord.amount;
                        delta = revert + apply;
                    }
                    accountDao.updateBalanceDelta(newRecord.accountId, delta);
                }

                recordDao.update(newRecord);
            });
        });
    }
}
