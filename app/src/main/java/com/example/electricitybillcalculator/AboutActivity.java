package com.example.electricitybillcalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    // Declare variables
    Button btnAboutBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect to About page layout
        setContentView(R.layout.activity_about);

        // Connect XML component to Java
        btnAboutBack = (Button) findViewById(R.id.btnAboutBack);

        // Attach click listener to Back button
        btnAboutBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                // Return to previous page
                finish();
            }
        });
    }
}
