
package com.apoorv.expensetracker;

import android.os.Bundle;
import android.app.DatePickerDialog;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class AddExpenseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge display
        WindowCompat.enableEdgeToEdge(getWindow());

        // Load Add Expense screen
        setContentView(R.layout.activity_add_expense);

        // Handle system bar padding
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.scrollView), (v, insets) -> {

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

        // 1. CATEGORY DROPDOWN

        Spinner spCategory = findViewById(R.id.spCategory);

        String[] categories = {
                "Food",
                "Travel",
                "Shopping",
                "Education",
                "Entertainment",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategory.setAdapter(adapter);

        // 2. DATE PICKER

        Button btnSelectDate = findViewById(R.id.btnSelectDate);

        Calendar calendar = Calendar.getInstance();

        btnSelectDate.setOnClickListener(v -> {

            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog =
                    new DatePickerDialog(
                            AddExpenseActivity.this,
                            (view, selectedYear,
                             selectedMonth, selectedDay) -> {

                                String selectedDate =
                                        selectedDay + "/"
                                                + (selectedMonth + 1) + "/"
                                                + selectedYear;

                                btnSelectDate.setText(selectedDate);
                            },
                            year,
                            month,
                            day
                    );

            // Prevent future dates
            datePickerDialog.getDatePicker().setMaxDate(
                    System.currentTimeMillis()
            );

            datePickerDialog.show();
        });

        // 3. CONNECT INPUT FIELDS

        EditText etAmount = findViewById(R.id.etAmount);

        EditText etDescription =
                findViewById(R.id.etDescription);

        Button btnSaveExpense =
                findViewById(R.id.btnSaveExpense);

        // 4. SAVE EXPENSE BUTTON

        btnSaveExpense.setOnClickListener(v -> {

            // Read entered amount
            String amountText =
                    etAmount.getText().toString().trim();

            // Read selected category
            String category =
                    spCategory.getSelectedItem().toString();

            // Read description
            String description =
                    etDescription.getText().toString().trim();

            // Read selected date
            String date =
                    btnSelectDate.getText().toString();

            // Validate amount
            if (amountText.isEmpty()) {
                etAmount.setError("Please enter an amount");
                etAmount.requestFocus();
                return;
            }

            double amount;

            try {
                amount = Double.parseDouble(amountText);

            } catch (NumberFormatException e) {

                etAmount.setError("Please enter a valid amount");
                etAmount.requestFocus();
                return;
            }

            // Reject zero, negative and invalid amounts
            if (!Double.isFinite(amount) || amount <= 0) {

                etAmount.setError(
                        "Amount must be greater than zero"
                );

                etAmount.requestFocus();
                return;
            }

            // Validate description
            if (description.isEmpty()) {

                etDescription.setError(
                        "Please enter a description"
                );

                etDescription.requestFocus();
                return;
            }

            // Validate date
            if (date.equals("Select Date")) {

                Toast.makeText(
                        AddExpenseActivity.this,
                        "Please select a date",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Create Expense object
            Expense expense = new Expense(
                    amount,
                    category,
                    description,
                    date
            );

            // Prevent repeated clicks while saving
            btnSaveExpense.setEnabled(false);
            btnSaveExpense.setText("Saving...");

            // Save expense into Room Database
            ExpenseStorage.addExpense(
                    AddExpenseActivity.this,
                    expense,
                    new ExpenseStorage.InsertCallback() {

                        @Override
                        public void onSuccess() {

                            btnSaveExpense.setEnabled(true);
                            btnSaveExpense.setText("Save Expense");

                            Toast.makeText(
                                    AddExpenseActivity.this,
                                    "Expense saved successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                        @Override
                        public void onError(Exception e) {

                            btnSaveExpense.setEnabled(true);
                            btnSaveExpense.setText("Save Expense");

                            Toast.makeText(
                                    AddExpenseActivity.this,
                                    "Unable to save expense: "
                                            + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );
        });
    }
}
