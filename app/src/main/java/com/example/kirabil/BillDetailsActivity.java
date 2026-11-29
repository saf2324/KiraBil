package com.example.kirabil;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    private TextView detailMonth;
    private TextView detailUsage;
    private TextView detailRebate;
    private TextView detailTotalCharges;
    private TextView detailFinalCost;
    private Button btnDeleteBill;
    private Button btnEditBill;

    private DatabaseHelper databaseHelper;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        initializeViews();

        databaseHelper = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        loadBillDetails();

        btnDeleteBill.setOnClickListener(v -> confirmDelete());

        btnEditBill.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    EditBillActivity.class
            );

            intent.putExtra("BILL_ID", billId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            loadBillDetails();
        }
    }

    private void initializeViews() {
        detailMonth = findViewById(R.id.detailMonth);
        detailUsage = findViewById(R.id.detailUsage);
        detailRebate = findViewById(R.id.detailRebate);
        detailTotalCharges = findViewById(R.id.detailTotalCharges);
        detailFinalCost = findViewById(R.id.detailFinalCost);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnEditBill = findViewById(R.id.btnEditBill);
    }

    private void loadBillDetails() {
        if (billId == -1) {
            Toast.makeText(
                    this,
                    "Bill record not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    int usage = cursor.getInt(
                            cursor.getColumnIndexOrThrow("usage")
                    );

                    int rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow("rebate")
                    );

                    double totalCharges = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("total_charges")
                    );

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost")
                    );

                    detailMonth.setText(month);
                    detailUsage.setText(usage + " kWh");
                    detailRebate.setText(rebate + "%");

                    detailTotalCharges.setText(
                            String.format(
                                    Locale.US,
                                    "RM%.2f",
                                    totalCharges
                            )
                    );

                    detailFinalCost.setText(
                            String.format(
                                    Locale.US,
                                    "RM%.2f",
                                    finalCost
                            )
                    );

                } else {
                    Toast.makeText(
                            this,
                            "Bill record not found",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                }
            } finally {
                cursor.close();
            }
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill record?")
                .setPositiveButton("Delete", (dialog, which) -> deleteBill())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteBill() {
        boolean deleted = databaseHelper.deleteBill(billId);

        if (deleted) {
            Toast.makeText(
                    this,
                    "Bill deleted successfully",
                    Toast.LENGTH_SHORT
            ).show();

            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(
                    this,
                    "Failed to delete bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
