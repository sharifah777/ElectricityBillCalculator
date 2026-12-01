package com.example.electricitybillcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.SeekBar;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Declare XML components
    Spinner spMonth;
    EditText etUnits;

    Button btnCalculate, btnSave, btnHistory, btnAbout;

    TextView tvTotal, tvRebate, tvFinal;
    SeekBar seekBarRebate;
    TextView tvRebatePercentage;

    // Database object
    DatabaseHelper databaseHelper;

    // Store calculation result
    double totalCharges = 0;
    double rebatePercentage = 0;
    double rebateAmount = 0;
    double finalCost = 0;

    boolean isCalculated = false;

    String calculatedMonth = "";
    String calculatedUnits = "";
    int calculatedRebate = -1;

    // Store month and rebate options
    String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect XML components to Java
        spMonth = (Spinner) findViewById(R.id.spMonth);
        seekBarRebate = (SeekBar) findViewById(R.id.seekBarRebate);
        tvRebatePercentage = (TextView) findViewById(R.id.tvRebatePercentage);
        etUnits = (EditText) findViewById(R.id.etUnits);

        btnCalculate = (Button) findViewById(R.id.btnCalculate);
        btnSave = (Button) findViewById(R.id.btnSave);
        btnHistory = (Button) findViewById(R.id.btnHistory);
        btnAbout = (Button) findViewById(R.id.btnAbout);

        tvTotal = (TextView) findViewById(R.id.tvTotal);
        tvRebate = (TextView) findViewById(R.id.tvRebate);
        tvFinal = (TextView) findViewById(R.id.tvFinal);

        // Create database helper object
        databaseHelper = new DatabaseHelper(this);

        // Create adapter for month spinner
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, months
        );

        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item
        );

        spMonth.setAdapter(monthAdapter);

        // Set rebate slider options
        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);

        tvRebatePercentage.setText("Selected Rebate: 0%");

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                        tvRebatePercentage.setText("Selected Rebate: " + progress + "%"
                        );

                        if (fromUser) {
                            isCalculated = false;
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Calculate button click listener
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateBill();
            }
        });

        // Save button click listener
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addBill();
            }
        });

        // History button click listener
        btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                startActivity(intent);
            }
        });

        // About button click listener
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
    }

    // Calculate electricity bill
    private void calculateBill() {

        // Get electricity units from EditText
        String unitsText = etUnits.getText().toString().trim();

        // Check whether input is empty
        if (unitsText.isEmpty()) {
            Toast.makeText(this, "Please enter electricity units", Toast.LENGTH_LONG).show();
            isCalculated = false;
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_LONG).show();
            isCalculated = false;
            return;
        }

        if (units <= 0) {
            Toast.makeText(this, "Units must be greater than zero", Toast.LENGTH_LONG).show();
            isCalculated = false;
            return;
        }

        if (units > 1000) {
            Toast.makeText(this, "Units cannot exceed 1000 kWh", Toast.LENGTH_LONG).show();
            isCalculated = false;
            return;
        }

        // Calculate total charges using example progressive rates
        totalCharges = calculateTotalCharges(units);

        // Get selected rebate percentage
        rebatePercentage = seekBarRebate.getProgress();

        // Calculate rebate amount
        rebateAmount = totalCharges * rebatePercentage / 100;

        // Calculate final cost
        finalCost = totalCharges - rebateAmount;

        // Display calculation result
        tvTotal.setText(String.format("RM %.2f", totalCharges));
        tvRebate.setText(String.format("RM %.2f", rebateAmount));
        tvFinal.setText(String.format("RM %.2f", finalCost));

        calculatedMonth = spMonth.getSelectedItem().toString();
        calculatedUnits = unitsText;
        calculatedRebate = seekBarRebate.getProgress();

        isCalculated = true;

        Toast.makeText(this, "Bill calculated successfully", Toast.LENGTH_SHORT).show();
    }

    // Calculate charges based on electricity usage
    private double calculateTotalCharges(int units) {

        double total = 0;

        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            total = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else if (units <= 1000) {
            total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }

        return total;
    }

    // Add bill into SQLite database
    private void addBill() {

        // Check whether calculation has been performed
        if (!isCalculated) {
            Toast.makeText(this, "Please calculate the bill first", Toast.LENGTH_LONG).show();
            return;
        }

        // Check whether input information has changed
        String currentMonth = spMonth.getSelectedItem().toString();
        String currentUnits = etUnits.getText().toString().trim();
        int currentRebate = seekBarRebate.getProgress();

        if (!currentMonth.equals(calculatedMonth) || !currentUnits.equals(calculatedUnits) || currentRebate != calculatedRebate) {

            isCalculated = false;

            Toast.makeText(this, "Input changed. Please calculate the bill again", Toast.LENGTH_LONG).show();
            return;
        }

        // Get selected month
        String month = spMonth.getSelectedItem().toString();

        // Get electricity units
        int units = Integer.parseInt(etUnits.getText().toString().trim()
        );

        // Create Bill object
        Bill bill = new Bill(0, month, units, totalCharges, rebatePercentage, rebateAmount, finalCost
        );

        // Save bill into database
        boolean result = databaseHelper.addBill(bill);

        if (result) {
            Toast.makeText(this, "Bill saved successfully", Toast.LENGTH_LONG).show();

            isCalculated = false;

        } else {
            Toast.makeText(this, "Failed to save bill", Toast.LENGTH_LONG).show();
        }
    }
}
