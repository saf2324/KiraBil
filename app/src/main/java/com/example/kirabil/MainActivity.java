package com.example.kirabil;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText editUsage;
    private SeekBar seekBarRebate;
    private TextView textRebate;
    private TextView textTotalCharges;
    private TextView textFinalCost;
    private TextView textRebateResult;
    private Button btnCalculate;
    private Button btnSave;
    private Button btnHistory;
    private Button btnAbout;

    private double totalCharges = 0;
    private double finalCost = 0;
    private boolean calculationCompleted = false;

    private DatabaseHelper databaseHelper;

    private String calculatedMonth;
    private int calculatedUsage;
    private int calculatedRebate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();

        databaseHelper = new DatabaseHelper(this);

        setupRebateSlider();
        setupCalculateButton();
        setupSaveButton();
        setupHistoryButton();
        setupAboutButton();
    }

    private void initializeViews() {
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUsage = findViewById(R.id.editUsage);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebate = findViewById(R.id.textRebate);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);
        textRebateResult = findViewById(R.id.textRebateResult);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);
    }

    private void setupRebateSlider() {
        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        textRebate.setText(progress + "%");
                        calculationCompleted = false;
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

    private void setupCalculateButton() {
        btnCalculate.setOnClickListener(v -> calculateBill());
    }

    private void calculateBill() {
        String usageInput = editUsage.getText().toString().trim();

        if (usageInput.isEmpty()) {
            editUsage.setError("Please enter electricity usage");
            editUsage.requestFocus();
            return;
        }

        int usage;

        try {
            usage = Integer.parseInt(usageInput);
        } catch (NumberFormatException e) {
            editUsage.setError("Invalid electricity usage");
            return;
        }

        if (usage < 1 || usage > 1000) {
            editUsage.setError("Usage must be between 1 and 1000 kWh");
            return;
        }

        int rebate = seekBarRebate.getProgress();

        totalCharges = calculateTotalCharges(usage);

        double rebateAmount = totalCharges * rebate / 100.0;

        finalCost = totalCharges - rebateAmount;

        textTotalCharges.setText(
                String.format(
                        Locale.US,
                        "Total Charges: RM %.2f",
                        totalCharges
                )
        );

        textFinalCost.setText(
                String.format(
                        Locale.US,
                        "Final Cost: RM %.2f",
                        finalCost
                )
        );

        textRebateResult.setText(
                String.format(
                        Locale.US,
                        "After %d%% rebate (RM %.2f)",
                        rebate,
                        rebateAmount
                )
        );

        calculatedMonth = spinnerMonth.getSelectedItem().toString();
        calculatedUsage = usage;
        calculatedRebate = rebate;

        calculationCompleted = true;

        Toast.makeText(
                this,
                "Bill calculated successfully",
                Toast.LENGTH_SHORT
        ).show();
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

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {

            if (!calculationCompleted) {
                Toast.makeText(
                        this,
                        "Please calculate your bill first",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            String currentUsage = editUsage.getText().toString().trim();

            if (!currentUsage.equals(String.valueOf(calculatedUsage))
                    || !spinnerMonth.getSelectedItem().toString().equals(calculatedMonth)) {

                calculationCompleted = false;

                Toast.makeText(
                        this,
                        "Please calculate your bill again",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            boolean inserted = databaseHelper.insertBill(
                    calculatedMonth,
                    calculatedUsage,
                    calculatedRebate,
                    totalCharges,
                    finalCost
            );

            if (inserted) {
                Toast.makeText(
                        this,
                        "Bill saved successfully!",
                        Toast.LENGTH_SHORT
                ).show();
            } else {
                Toast.makeText(
                        this,
                        "Failed to save bill",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void setupHistoryButton() {
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
        });
    }

    private void setupAboutButton() {
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });
    }
}
