package com.example.krishwallet.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.krishwallet.data.entities.Record;

import java.util.List;

@Dao
public interface RecordDao {
    @Insert
    long insert(Record record);

    @Update
    int update(Record record);

    @Delete
    int delete(Record record);

    @Query("SELECT * FROM records WHERE userId = :userId ORDER BY datetime DESC")
    LiveData<List<Record>> getAllRecords(long userId);

    @Query("SELECT * FROM records WHERE userId = :userId AND accountId = :accountId ORDER BY datetime DESC")
    LiveData<List<Record>> getRecordsByAccount(long userId, long accountId);

    @Query("SELECT * FROM records WHERE userId = :userId AND type = :type ORDER BY datetime DESC")
    LiveData<List<Record>> getRecordsByType(long userId, String type);

    @Query("SELECT * FROM records WHERE userId = :userId AND category = :category ORDER BY datetime DESC")
    LiveData<List<Record>> getRecordsByCategory(long userId, String category);

    @Query("SELECT DISTINCT category FROM records WHERE userId = :userId ORDER BY category ASC")
    LiveData<List<String>> getAllCategories(long userId);

    @Query("SELECT * FROM records WHERE id = :id LIMIT 1")
    Record getByIdSync(long id);
}
