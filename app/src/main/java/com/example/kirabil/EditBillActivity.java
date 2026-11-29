package com.example.kirabil;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditBillActivity extends AppCompatActivity {

    private Spinner editSpinnerMonth;
    private EditText editBillUsage;
    private SeekBar editSeekBarRebate;
    private TextView editTextRebate;
    private Button btnUpdateBill;
    private Button btnCancelEdit;

    private DatabaseHelper databaseHelper;
    private int billId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        initializeViews();

        databaseHelper = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        setupRebateSlider();
        loadBillData();

        btnUpdateBill.setOnClickListener(v -> updateBill());
        btnCancelEdit.setOnClickListener(v -> finish());
    }

    private void initializeViews() {
        editSpinnerMonth = findViewById(R.id.editSpinnerMonth);
        editBillUsage = findViewById(R.id.editBillUsage);
        editSeekBarRebate = findViewById(R.id.editSeekBarRebate);
        editTextRebate = findViewById(R.id.editTextRebate);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);
    }

    private void setupRebateSlider() {
        editSeekBarRebate.setMax(5);

        editSeekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        editTextRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );
    }

    private void loadBillData() {
        if (billId == -1) {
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

                    editBillUsage.setText(String.valueOf(usage));

                    String[] months = getResources().getStringArray(
                            R.array.months
                    );

                    for (int i = 0; i < months.length; i++) {
                        if (months[i].equals(month)) {
                            editSpinnerMonth.setSelection(i);
                            break;
                        }
                    }

                    editSeekBarRebate.setProgress(rebate);
                    editTextRebate.setText(rebate + "%");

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

    private void updateBill() {
        String usageInput = editBillUsage.getText().toString().trim();

        if (usageInput.isEmpty()) {
            editBillUsage.setError("Please enter electricity usage");
            editBillUsage.requestFocus();
            return;
        }

        int usage;

        try {
            usage = Integer.parseInt(usageInput);
        } catch (NumberFormatException e) {
            editBillUsage.setError("Invalid electricity usage");
            return;
        }

        if (usage < 1 || usage > 1000) {
            editBillUsage.setError("Usage must be between 1 and 1000 kWh");
            return;
        }

        String month = editSpinnerMonth.getSelectedItem().toString();
        int rebate = editSeekBarRebate.getProgress();

        double totalCharges = calculateTotalCharges(usage);
        double rebateAmount = totalCharges * rebate / 100.0;
        double finalCost = totalCharges - rebateAmount;

        boolean updated = databaseHelper.updateBill(
                billId,
                month,
                usage,
                rebate,
                totalCharges,
                finalCost
        );

        if (updated) {
            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(
                    this,
                    "Failed to update bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private double calculateTotalCharges(int usage) {
        double charges = 0;

        if (usage <= 200) {
            charges = usage * 0.218;
        } else if (usage <= 300) {
            charges = (200 * 0.218)
                    + ((usage - 200) * 0.334);
        } else if (usage <= 600) {
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((usage - 300) * 0.516);
        } else {
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((usage - 600) * 0.546);
        }

        return charges;
    }
}
