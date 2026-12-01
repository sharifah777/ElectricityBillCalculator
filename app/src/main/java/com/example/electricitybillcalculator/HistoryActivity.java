package com.example.electricitybillcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    // Declare variables
    ListView listViewBills;

    DatabaseHelper databaseHelper;

    ArrayList<Bill> billList;
    ArrayList<String> displayList;
    ArrayList<Integer> billIDs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Connect XML component
        listViewBills = (ListView) findViewById(R.id.listViewBills);

        // Create database object
        databaseHelper = new DatabaseHelper(this);

        // Create ArrayLists
        billList = new ArrayList<Bill>();
        displayList = new ArrayList<String>();
        billIDs = new ArrayList<Integer>();

        // When user clicks a bill
        listViewBills.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {

                int selectedID = billIDs.get(position);

                Intent intent = new Intent(HistoryActivity.this, BillDetailsActivity.class);

                intent.putExtra("BILL_ID", selectedID);
                startActivity(intent);
            }
        });
    }

    // Load saved bills when page appears
    @Override
    protected void onResume() {
        super.onResume();
        displayBills();
    }

    // Retrieve and display all bills
    private void displayBills() {

        // Clear previous records
        billList.clear();
        displayList.clear();
        billIDs.clear();

        // Get all bills from database
        billList = databaseHelper.getAllBills();

        // Check whether records exist
        if (billList.isEmpty()) {

            Toast.makeText(this, "No saved bills found", Toast.LENGTH_SHORT).show();
        }

        // Add month and final cost to display list
        for (Bill bill : billList) {

            String record = bill.getMonth();

            displayList.add(record);

            // Store ID separately for opening details
            billIDs.add(bill.getId());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_list_item_1, displayList
        ) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {

                android.widget.LinearLayout row = new android.widget.LinearLayout(HistoryActivity.this);

                row.setLayoutParams(new android.widget.AbsListView.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.WRAP_CONTENT
                ));

                row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setPadding(12, 12, 12, 12);

                android.widget.TextView monthText = new android.widget.TextView(HistoryActivity.this);

                monthText.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                        0,
                        android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                ));

                monthText.setText(billList.get(position).getMonth());
                monthText.setTextColor(android.graphics.Color.parseColor("#263F5B"));
                monthText.setTextSize(17);
                monthText.setTypeface(null, android.graphics.Typeface.BOLD);

                android.widget.TextView costText = new android.widget.TextView(HistoryActivity.this);

                costText.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1
                ));

                costText.setText("RM " + String.format("%.2f", billList.get(position).getFinalCost()));
                costText.setTextColor(android.graphics.Color.parseColor("#263F5B"));
                costText.setTextSize(17);
                costText.setTypeface(null, android.graphics.Typeface.BOLD);
                costText.setGravity(android.view.Gravity.END);

                row.addView(monthText);
                row.addView(costText);

                return row;
            }
        };

        // Attach adapter to ListView
        listViewBills.setAdapter(adapter);
    }
}
