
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

    // Identify whether we are adding or editing an expense
    private boolean isEditMode = false;

    // Store the ID of the expense being edited
    private int expenseId = -1;

    // Input fields
    private EditText etAmount;
    private EditText etDescription;
    private Spinner spCategory;
    private Button btnSelectDate;
    private Button btnSaveExpense;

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

        // Connect input fields
        etAmount = findViewById(R.id.etAmount);
        etDescription = findViewById(R.id.etDescription);
        spCategory = findViewById(R.id.spCategory);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSaveExpense = findViewById(R.id.btnSaveExpense);

        // Check whether this Activity was opened for editing
        isEditMode = getIntent().getBooleanExtra("editMode", false);

        if (isEditMode) {
            expenseId = getIntent().getIntExtra("expenseId", -1);

            // Change button text in Edit mode
            btnSaveExpense.setText("Update Expense");
        }

        // 1. CATEGORY DROPDOWN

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

        // Fill existing details when editing
        if (isEditMode) {
            loadExpenseDetails();
        }

        // 2. DATE PICKER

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

        // 3. SAVE / UPDATE BUTTON

        btnSaveExpense.setOnClickListener(v -> saveExpense());
    }

    // Load existing expense details into the form
    private void loadExpenseDetails() {

        double amount = getIntent().getDoubleExtra("amount", 0);

        String category = getIntent().getStringExtra("category");
        String description = getIntent().getStringExtra("description");
        String date = getIntent().getStringExtra("date");

        // Fill amount
        etAmount.setText(String.valueOf(amount));

        // Fill description
        etDescription.setText(description);

        // Select existing category
        if (category != null) {
            for (int i = 0; i < spCategory.getCount(); i++) {

                if (spCategory.getItemAtPosition(i)
                        .toString().equalsIgnoreCase(category)) {

                    spCategory.setSelection(i);
                    break;
                }
            }
        }

        // Fill existing date
        if (date != null) {
            btnSelectDate.setText(date);
        }
    }

    // Validate inputs and save or update expense
    private void saveExpense() {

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

        // Restore original database ID when editing
        if (isEditMode) {
            expense.setId(expenseId);
        }

        // Prevent repeated clicks
        btnSaveExpense.setEnabled(false);
        btnSaveExpense.setText(
                isEditMode ? "Updating..." : "Saving..."
        );

        if (isEditMode) {

            // Update existing expense in Room Database
            ExpenseStorage.updateExpense(
                    AddExpenseActivity.this,
                    expense,
                    new ExpenseStorage.UpdateCallback() {

                        @Override
                        public void onSuccess() {

                            Toast.makeText(
                                    AddExpenseActivity.this,
                                    "Expense updated successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            // Return to History screen
                            finish();
                        }

                        @Override
                        public void onError(Exception e) {

                            btnSaveExpense.setEnabled(true);
                            btnSaveExpense.setText("Update Expense");

                            Toast.makeText(
                                    AddExpenseActivity.this,
                                    "Unable to update expense: "
                                            + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } else {

            // Add a new expense to Room Database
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
        }
    }
}
