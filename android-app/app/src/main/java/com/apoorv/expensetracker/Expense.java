package com.apoorv.expensetracker;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

// This class represents the expenses table in Room Database
@Entity(tableName = "expenses")
public class Expense {

    // Variables to store expense information

    // Unique ID generated automatically for every expense
    @PrimaryKey(autoGenerate = true)
    private int id;

    private double amount;
    private String category;
    private String description;
    private String date;

    // Constructor to initialize an expense object
    public Expense(double amount, String category,
                   String description, String date) {

        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
    }

    // Return the unique expense ID
    public int getId() {
        return id;
    }

    // Return the expense amount
    public double getAmount() {
        return amount;
    }

    // Return the expense category
    public String getCategory() {
        return category;
    }

    // Return the expense description
    public String getDescription() {
        return description;
    }

    // Return the expense date
    public String getDate() {
        return date;
    }

    // Set the generated ID
    public void setId(int id) {
        this.id = id;
    }
}
