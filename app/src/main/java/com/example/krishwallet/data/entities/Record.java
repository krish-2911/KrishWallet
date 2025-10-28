package com.example.krishwallet.data.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.Date;

@Entity(
    tableName = "records",
    foreignKeys = @ForeignKey(
        entity = Account.class,
        parentColumns = "id",
        childColumns = "accountId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("accountId"), @Index("userId")}
)
public class Record implements Serializable {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId; // Foreign key to User

    @NonNull
    public String type; // "Expense" or "Income"

    public long accountId;

    @NonNull
    public String accountName;

    public double amount;

    @NonNull
    public String currency;

    @NonNull
    public String category;

    @NonNull
    public Date datetime;

    public Record(long userId, @NonNull String type, long accountId, @NonNull String accountName, 
                  double amount, @NonNull String currency, @NonNull String category, 
                  @NonNull Date datetime) {
        this.userId = userId;
        this.type = type;
        this.accountId = accountId;
        this.accountName = accountName;
        this.amount = amount;
        this.currency = currency;
        this.category = category;
        this.datetime = datetime;
    }
}
