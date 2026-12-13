
package com.apoorv.expensetracker;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

// DAO defines operations that can be performed on the expenses table
@Dao
public interface ExpenseDao {

    // Insert a new expense into the database
    @Insert
    void insertExpense(Expense expense);

    // Retrieve all expenses from the database
    @Query("SELECT * FROM expenses ORDER BY id DESC")
    List<Expense> getAllExpenses();

    // Delete a particular expense
    @Delete
    void deleteExpense(Expense expense);

    // Update an existing expense
    @Update
    void updateExpense(Expense expense);
}
