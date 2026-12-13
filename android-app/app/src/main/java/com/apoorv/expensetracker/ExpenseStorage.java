
package com.apoorv.expensetracker;

import android.content.Context;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Manages expense storage using Room Database
public class ExpenseStorage {

    // Callback to report the result of saving an expense
    public interface InsertCallback {
        void onSuccess();
        void onError(Exception e);
    }

    // Callback to return expenses after retrieving them
    public interface ExpenseCallback {
        void onExpensesLoaded(List<Expense> expenses);
    }

    // Callback to report the result of deleting an expense
    public interface DeleteCallback {
        void onSuccess();
        void onError(Exception e);
    }

    // Callback to report the result of updating an expense
    public interface UpdateCallback {
        void onSuccess();
        void onError(Exception e);
    }

    // Background thread for database operations
    private static final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    // Add a new expense to Room Database
    public static void addExpense(
            Context context,
            Expense expense,
            InsertCallback callback) {

        databaseExecutor.execute(() -> {
            try {
                ExpenseDatabase database =
                        ExpenseDatabase.getDatabase(context);

                database.expenseDao().insertExpense(expense);

                // Notify Activity after successful insertion
                new android.os.Handler(
                        android.os.Looper.getMainLooper()
                ).post(callback::onSuccess);

            } catch (Exception e) {

                // Notify Activity if insertion fails
                new android.os.Handler(
                        android.os.Looper.getMainLooper()
                ).post(() -> callback.onError(e));
            }
        });
    }

    // Retrieve all expenses from Room Database
    public static void getExpenses(
            Context context,
            ExpenseCallback callback) {

        databaseExecutor.execute(() -> {
            try {
                ExpenseDatabase database =
                        ExpenseDatabase.getDatabase(context);

                List<Expense> expenses =
                        database.expenseDao().getAllExpenses();

                // Return result to the main UI thread
                android.os.Handler mainHandler =
                        new android.os.Handler(
                                android.os.Looper.getMainLooper()
                        );

                mainHandler.post(() ->
                        callback.onExpensesLoaded(expenses)
                );

            } catch (Exception e) {

                // Log database retrieval errors
                android.util.Log.e(
                        "ExpenseStorage",
                        "Unable to retrieve expenses",
                        e
                );
            }
        });
    }

    // Delete an expense from Room Database
    public static void deleteExpense(
            Context context,
            Expense expense,
            DeleteCallback callback) {

        databaseExecutor.execute(() -> {
            try {
                ExpenseDatabase database =
                        ExpenseDatabase.getDatabase(context);

                database.expenseDao().deleteExpense(expense);

                // Return to the main thread after successful deletion
                new android.os.Handler(
                        android.os.Looper.getMainLooper()
                ).post(callback::onSuccess);

            } catch (Exception e) {

                // Report the error on the main thread
                new android.os.Handler(
                        android.os.Looper.getMainLooper()
                ).post(() -> callback.onError(e));
            }
        });
    }

    // Update an existing expense in Room Database
    public static void updateExpense(
            Context context,
            Expense expense,
            UpdateCallback callback) {

        databaseExecutor.execute(() -> {
            try {
                ExpenseDatabase database =
                        ExpenseDatabase.getDatabase(context);

                database.expenseDao().updateExpense(expense);

                // Notify Activity after successful update
                new android.os.Handler(
                        android.os.Looper.getMainLooper()
                ).post(callback::onSuccess);

            } catch (Exception e) {

                // Report update error on the main thread
                new android.os.Handler(
                        android.os.Looper.getMainLooper()
                ).post(() -> callback.onError(e));
            }
        });
    }
}
