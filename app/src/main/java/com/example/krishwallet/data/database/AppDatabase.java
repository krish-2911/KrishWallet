package com.example.krishwallet.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import androidx.room.TypeConverters;

import com.example.krishwallet.data.converters.DateConverter;
import com.example.krishwallet.data.dao.AccountDao;
import com.example.krishwallet.data.dao.RecordDao;
import com.example.krishwallet.data.dao.UserDao;
import com.example.krishwallet.data.entities.Account;
import com.example.krishwallet.data.entities.Record;
import com.example.krishwallet.data.entities.User;

@Database(entities = {Account.class, Record.class, User.class}, version = 4, exportSchema = false)
@TypeConverters({DateConverter.class})
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract AccountDao accountDao();
    public abstract RecordDao recordDao();
    public abstract UserDao userDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "krishwallet.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}


