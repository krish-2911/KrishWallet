package com.example.krishwallet.data.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "accounts")
public class Account implements Serializable {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId; // Foreign key to User

    @NonNull
    public String name;

    @NonNull
    public String currencyCode;

    @NonNull
    public String currencySymbol;

    @NonNull
    public String type; // Cash / General / Savings

    public double initialAmount;
    public double balance;

    public Account(long userId, @NonNull String name,
                   @NonNull String currencyCode,
                   @NonNull String currencySymbol,
                   @NonNull String type,
                   double initialAmount,
                   double balance) {
        this.userId = userId;
        this.name = name;
        this.currencyCode = currencyCode;
        this.currencySymbol = currencySymbol;
        this.type = type;
        this.initialAmount = initialAmount;
        this.balance = balance;
    }
}


