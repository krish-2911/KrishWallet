package com.example.krishwallet.data.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "users")
public class User implements Serializable {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String email;

    @NonNull
    public String password;

    @NonNull
    public String name;

    public User(@NonNull String email, @NonNull String password, @NonNull String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }
}
