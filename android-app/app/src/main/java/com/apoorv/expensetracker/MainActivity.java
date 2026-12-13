
package com.apoorv.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Dashboard views
    private TextView tvTotalExpenses;

    // Logcat tag for debugging monthly expenses
    private static final String TAG = "MonthlyDebug";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge display
        WindowCompat.enableEdgeToEdge(getWindow());

        // Load dashboard XML layout
        setContentView(R.layout.activity_main);

        // Handle system bar padding
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Connect monthly expense TextView
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);

        // Add Expense button
        Button btnAddExpense = findViewById(R.id.btnAddExpense);

        btnAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AddExpenseActivity.class
            );

            startActivity(intent);
        });

        // View History button
        Button btnViewHistory = findViewById(R.id.btnViewHistory);

        btnViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    ViewExpensesActivity.class
            );

            startActivity(intent);
        });
    }

    // Refresh dashboard whenever it becomes visible
    @Override
    protected void onResume() {
        super.onResume();

        loadMonthlyExpenses();
    }

    // Retrieve expenses from Room Database
    private void loadMonthlyExpenses() {

        ExpenseStorage.getExpenses(
                this,
                expenses -> calculateMonthlyExpenses(expenses)
        );
    }

    // Calculate total expenses for the current month
    private void calculateMonthlyExpenses(List<Expense> expenses) {

        // Get the current month and year
        Calendar currentCalendar = Calendar.getInstance();

        int currentMonth =
                currentCalendar.get(Calendar.MONTH) + 1;

        int currentYear =
                currentCalendar.get(Calendar.YEAR);

        // Log current device month and year
        Log.d(TAG, "Current month: " + currentMonth
                + ", Current year: " + currentYear);

        double monthlyTotal = 0;

        // Check whether the database returned any expenses
        Log.d(TAG, "Total expenses retrieved: " + expenses.size());

        // Loop through all expenses
        for (Expense expense : expenses) {

            try {

                // Read the saved expense date
                String savedDate = expense.getDate();

                // Log the original date and amount
                Log.d(TAG, "Expense date: " + savedDate
                        + ", Amount: " + expense.getAmount());

                // Expected date format: day/month/year
                String[] dateParts = savedDate.trim().split("/");

                if (dateParts.length != 3) {
                    Log.d(TAG, "Invalid date format: " + savedDate);
                    continue;
                }

                // Extract month and year
                int expenseMonth =
                        Integer.parseInt(dateParts[1].trim());

                int expenseYear =
                        Integer.parseInt(dateParts[2].trim());

                // Log parsed month and year
                Log.d(TAG, "Parsed month: " + expenseMonth
                        + ", Parsed year: " + expenseYear);

                // Include only current month's expenses
                if (expenseMonth == currentMonth
                        && expenseYear == currentYear) {

                    monthlyTotal += expense.getAmount();

                    Log.d(TAG, "Expense included in monthly total");
                } else {
                    Log.d(TAG, "Expense excluded from monthly total");
                }

            } catch (Exception e) {

                // Log invalid or unexpected date values
                Log.e(TAG, "Error processing expense date", e);
            }
        }

        // Log final calculated monthly total
        Log.d(TAG, "Final monthly total: " + monthlyTotal);

        // Display monthly total in Indian Rupees
        tvTotalExpenses.setText(
                String.format(
                        Locale.US,
                        "₹%.2f",
                        monthlyTotal
                )
        );
    }
}
