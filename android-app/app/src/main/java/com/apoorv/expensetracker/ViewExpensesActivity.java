
package com.apoorv.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;
import java.util.Locale;

public class ViewExpensesActivity extends AppCompatActivity {

    // Declare views that we need to access
    private LinearLayout layoutExpenseList;
    private TextView tvTotalAmount;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge screen display
        WindowCompat.enableEdgeToEdge(getWindow());

        // Connect the XML layout to this Activity
        setContentView(R.layout.activity_view_expenses);

        // Handle system bars and screen padding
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

        // Connect XML views with Java
        layoutExpenseList = findViewById(R.id.layoutExpenseList);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        // Back button functionality
        TextView btnHistoryBack =
                findViewById(R.id.btnHistoryBack);

        btnHistoryBack.setOnClickListener(v -> finish());
    }

    // Reload expenses whenever History screen becomes active
    @Override
    protected void onResume() {
        super.onResume();
        displayExpenses();
    }

    // Retrieve expenses asynchronously from Room Database
    private void displayExpenses() {

        ExpenseStorage.getExpenses(
                this,
                expenses -> showExpenses(expenses)
        );
    }

    // Display expenses on the History screen
    private void showExpenses(List<Expense> expenses) {

        // Clear previously displayed cards
        layoutExpenseList.removeAllViews();

        // Check whether the expense list is empty
        if (expenses.isEmpty()) {

            tvEmptyState.setVisibility(View.VISIBLE);
            tvTotalAmount.setText("₹0.00");

            return;

        } else {
            tvEmptyState.setVisibility(View.GONE);
        }

        // Variable to calculate total expenses
        double total = 0;

        // Create a LayoutInflater
        LayoutInflater inflater = LayoutInflater.from(this);

        // Loop through every expense
        for (Expense expense : expenses) {

            // Add current expense amount to total
            total += expense.getAmount();

            // Inflate one expense card
            View expenseView = inflater.inflate(
                    R.layout.item_expense,
                    layoutExpenseList,
                    false
            );

            // Connect TextViews from the expense card
            TextView tvDescription =
                    expenseView.findViewById(R.id.tvExpenseDescription);

            TextView tvCategory =
                    expenseView.findViewById(R.id.tvExpenseCategory);

            TextView tvDate =
                    expenseView.findViewById(R.id.tvExpenseDate);

            TextView tvAmount =
                    expenseView.findViewById(R.id.tvExpenseAmount);

            // Connect ImageView
            ImageView ivExpenseIcon =
                    expenseView.findViewById(R.id.ivExpenseIcon);

            // Set actual expense information
            tvDescription.setText(expense.getDescription());
            tvCategory.setText(expense.getCategory());
            tvDate.setText(expense.getDate());

            // Set category-specific icon
            ivExpenseIcon.setImageResource(
                    getCategoryIcon(expense.getCategory())
            );

            // Format amount in Indian Rupees
            tvAmount.setText(
                    String.format(
                            Locale.US,
                            "₹%.2f",
                            expense.getAmount()
                    )
            );

            // ---------------------------------
            // DELETE EXPENSE FUNCTIONALITY
            // ---------------------------------

            // Connect Delete button
            ImageButton btnDeleteExpense =
                    expenseView.findViewById(R.id.btnDeleteExpense);

            // Handle Delete button click
            btnDeleteExpense.setOnClickListener(v -> {

                // Ask for confirmation before deleting
                new AlertDialog.Builder(this)
                        .setTitle("Delete Expense")
                        .setMessage(
                                "Are you sure you want to delete this expense?"
                        )
                        .setNegativeButton("Cancel", (dialog, which) -> {
                            dialog.dismiss();
                        })
                        .setPositiveButton("Delete", (dialog, which) -> {

                            // Prevent repeated clicks
                            btnDeleteExpense.setEnabled(false);

                            // Delete expense from Room Database
                            ExpenseStorage.deleteExpense(
                                    this,
                                    expense,
                                    new ExpenseStorage.DeleteCallback() {

                                        @Override
                                        public void onSuccess() {

                                            Toast.makeText(
                                                    ViewExpensesActivity.this,
                                                    "Expense deleted successfully!",
                                                    Toast.LENGTH_SHORT
                                            ).show();

                                            // Refresh History after deletion
                                            displayExpenses();
                                        }

                                        @Override
                                        public void onError(Exception e) {

                                            btnDeleteExpense.setEnabled(true);

                                            Toast.makeText(
                                                    ViewExpensesActivity.this,
                                                    "Unable to delete expense: "
                                                            + e.getMessage(),
                                                    Toast.LENGTH_LONG
                                            ).show();
                                        }
                                    }
                            );
                        })
                        .show();
            });

            // ---------------------------------
            // EDIT EXPENSE FUNCTIONALITY
            // ---------------------------------

            // Connect Edit button
            ImageButton btnEditExpense =
                    expenseView.findViewById(R.id.btnEditExpense);

            // Handle Edit button click
            btnEditExpense.setOnClickListener(v -> {

                // Open AddExpenseActivity in Edit mode
                Intent intent = new Intent(
                        ViewExpensesActivity.this,
                        AddExpenseActivity.class
                );

                // Pass editing mode
                intent.putExtra("editMode", true);

                // Pass existing expense details
                intent.putExtra("expenseId", expense.getId());
                intent.putExtra("amount", expense.getAmount());
                intent.putExtra("category", expense.getCategory());
                intent.putExtra("description", expense.getDescription());
                intent.putExtra("date", expense.getDate());

                // Open the Add Expense screen
                startActivity(intent);
            });

            // Add completed card to expense list
            layoutExpenseList.addView(expenseView);
        }

        // Display total expenses
        tvTotalAmount.setText(
                String.format(Locale.US, "₹%.2f", total)
        );
    }

    // Return drawable resource according to expense category
    private int getCategoryIcon(String category) {

        switch (category.trim().toLowerCase(Locale.ROOT)) {

            case "food":
                return R.drawable.ic_food;

            case "travel":
                return R.drawable.ic_travel;

            case "shopping":
                return R.drawable.ic_shopping;

            case "education":
                return R.drawable.ic_education;

            case "entertainment":
                return R.drawable.ic_movie;

            default:
                return R.drawable.ic_category;
        }
    }
}
