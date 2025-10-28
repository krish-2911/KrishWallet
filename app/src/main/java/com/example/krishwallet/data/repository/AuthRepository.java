package com.example.krishwallet.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.krishwallet.data.dao.UserDao;
import com.example.krishwallet.data.database.AppDatabase;
import com.example.krishwallet.data.entities.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AuthRepository {
    private UserDao userDao;
    private ExecutorService executor;

    public AuthRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        userDao = database.userDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String error);
    }

    public void registerUser(String email, String password, String name, AuthCallback callback) {
        executor.execute(() -> {
            try {
                // Check if user already exists
                User existingUser = userDao.getUserByEmail(email);
                if (existingUser != null) {
                    new Handler(Looper.getMainLooper()).post(() -> 
                        callback.onError("User with this email already exists"));
                    return;
                }

                // Create new user
                User newUser = new User(email, password, name);
                long userId = userDao.insertUser(newUser);
                newUser.id = userId;

                new Handler(Looper.getMainLooper()).post(() -> 
                    callback.onSuccess(newUser));
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> 
                    callback.onError("Registration failed: " + e.getMessage()));
            }
        });
    }

    public void loginUser(String email, String password, AuthCallback callback) {
        executor.execute(() -> {
            try {
                User user = userDao.loginUser(email, password);
                if (user != null) {
                    new Handler(Looper.getMainLooper()).post(() -> 
                        callback.onSuccess(user));
                } else {
                    new Handler(Looper.getMainLooper()).post(() -> 
                        callback.onError("Invalid email or password"));
                }
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> 
                    callback.onError("Login failed: " + e.getMessage()));
            }
        });
    }

    public void getUserById(long userId, AuthCallback callback) {
        executor.execute(() -> {
            try {
                User user = userDao.getUserById(userId);
                if (user != null) {
                    new Handler(Looper.getMainLooper()).post(() -> 
                        callback.onSuccess(user));
                } else {
                    new Handler(Looper.getMainLooper()).post(() -> 
                        callback.onError("User not found"));
                }
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> 
                    callback.onError("Failed to get user: " + e.getMessage()));
            }
        });
    }
}
