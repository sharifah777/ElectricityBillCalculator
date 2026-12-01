package com.example.electricitybillcalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.SeekBar;
import android.app.AlertDialog;
import android.content.DialogInterface;

import androidx.appcompat.app.AppCompatActivity;

public class BillDetailsActivity extends AppCompatActivity {

    // Declare variables
    Spinner spMonthDetails;

    SeekBar seekBarRebateDetails;

    EditText etUnitsDetails;

    TextView tvRebatePercentageDetails;
    TextView tvTotalDetails;
    TextView tvRebateDetails;
    TextView tvFinalDetails;

    Button btnUpdate, btnDelete;

    DatabaseHelper databaseHelper;

    Bill selectedBill;

    int billID;

    String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        // Connect XML components
        spMonthDetails = (Spinner) findViewById(R.id.spMonthDetails);
        seekBarRebateDetails = (SeekBar) findViewById(R.id.seekBarRebateDetails);
        tvRebatePercentageDetails = (TextView) findViewById(R.id.tvRebatePercentageDetails);

        etUnitsDetails = (EditText) findViewById(R.id.etUnitsDetails);

        tvTotalDetails = (TextView) findViewById(R.id.tvTotalDetails);
        tvRebateDetails = (TextView) findViewById(R.id.tvRebateDetails);
        tvFinalDetails = (TextView) findViewById(R.id.tvFinalDetails);

        btnUpdate = (Button) findViewById(R.id.btnUpdate);
        btnDelete = (Button) findViewById(R.id.btnDelete);

        // Create database object
        databaseHelper = new DatabaseHelper(this);

        // Get bill ID from HistoryActivity
        billID = getIntent().getIntExtra("BILL_ID", -1);

        // Load spinner options
        loadSpinners();

        // Set rebate slider options
        seekBarRebateDetails.setMax(5);

        seekBarRebateDetails.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                        tvRebatePercentageDetails.setText("Selected Rebate: " + progress + "%"
                        );
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Display selected bill
        loadBillDetails();

        // Update button click listener
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateBill();
            }
        });

        // Delete button click listener
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmDelete();
            }
        });
    }

    // Load month spinner
    private void loadSpinners() {

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, months
        );

        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item
        );

        spMonthDetails.setAdapter(monthAdapter);
    }

    // Retrieve selected bill from database
    private void loadBillDetails() {

        selectedBill = databaseHelper.getBill(billID);

        if (selectedBill == null) {

            Toast.makeText(this, "Bill record not found", Toast.LENGTH_LONG).show();

            finish();
            return;
        }

        // Display billing month
        for (int i = 0; i < months.length; i++) {

            if (months[i].equals(selectedBill.getMonth())) {
                spMonthDetails.setSelection(i);
                break;
            }
        }

        // Display electricity units
        etUnitsDetails.setText(String.valueOf(selectedBill.getUnits())
        );

        // Display rebate percentage
        int rebate = (int) selectedBill.getRebatePercentage();

        seekBarRebateDetails.setProgress(rebate);

        tvRebatePercentageDetails.setText("Selected Rebate: " + rebate + "%"
        );

        // Display charges
        tvTotalDetails.setText(String.format("RM %.2f", selectedBill.getTotalCharges())
        );

        tvRebateDetails.setText(String.format("RM %.2f", selectedBill.getRebateAmount())
        );

        tvFinalDetails.setText(String.format("RM %.2f", selectedBill.getFinalCost())
        );
    }

    // Update bill information
    private void updateBill() {

        // Get updated units
        String unitsText = etUnitsDetails.getText().toString().trim();

        if (unitsText.isEmpty()) {

            Toast.makeText(this, "Please enter electricity units", Toast.LENGTH_LONG).show();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid units", Toast.LENGTH_LONG).show();
            return;
        }

        if (units <= 0) {

            Toast.makeText(this, "Units must be greater than zero", Toast.LENGTH_LONG).show();
            return;
        }

        if (units > 1000) {

            Toast.makeText(this, "Units cannot exceed 1000 kWh", Toast.LENGTH_LONG).show();
            return;
        }

        // Get updated month and rebate
        String month = spMonthDetails.getSelectedItem().toString();

        double rebatePercentage = seekBarRebateDetails.getProgress();

        // Recalculate total charges
        double totalCharges = calculateTotalCharges(units);

        // Calculate rebate and final cost
        double rebateAmount = totalCharges * rebatePercentage / 100;

        double finalCost = totalCharges - rebateAmount;

        // Update Bill object
        selectedBill.setMonth(month);
        selectedBill.setUnits(units);
        selectedBill.setTotalCharges(totalCharges);
        selectedBill.setRebatePercentage(rebatePercentage);
        selectedBill.setRebateAmount(rebateAmount);
        selectedBill.setFinalCost(finalCost);

        // Update record in database
        boolean result = databaseHelper.updateBill(selectedBill);

        if (result) {

            Toast.makeText(this, "Bill updated successfully", Toast.LENGTH_LONG).show();

            finish();

        } else {

            Toast.makeText(this, "Failed to update bill", Toast.LENGTH_LONG).show();
        }
    }

    // Calculate electricity charges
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

    // Display delete confirmation
    private void confirmDelete() {

        new AlertDialog.Builder(BillDetailsActivity.this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteBill();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    // Delete selected bill
    private void deleteBill() {

        boolean result = databaseHelper.deleteBill(billID);

        if (result) {

            Toast.makeText(this, "Bill deleted successfully", Toast.LENGTH_LONG).show();
            finish();

        } else {

            Toast.makeText(this, "Failed to delete bill", Toast.LENGTH_LONG).show();
        }
    }
}
