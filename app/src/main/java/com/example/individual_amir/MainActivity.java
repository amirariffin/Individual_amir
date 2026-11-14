package com.example.individual_amir;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editTextUnits;
    SeekBar seekBarRebate;
    TextView textRebateLabel, textTotalCharges, textFinalCost;
    Button btnCalculateSave, btnViewHistory, btnAbout;
    DataHelper dbHelper;
    int selectedRebate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);
        setTitle("Electricity Bill Estimator");

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebateLabel = findViewById(R.id.textRebateLabel);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);
        btnCalculateSave = findViewById(R.id.btnCalculateSave);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnAbout = findViewById(R.id.btnAbout);

        // Setup Month Spinner (Jan ~ Dec)
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(monthAdapter);

        // Setup SeekBar Slider (0% - 5%)
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedRebate = progress;
                textRebateLabel.setText("Rebate Percentage: " + selectedRebate + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Calculate, Display on Same Page, and Store in SQLite
        btnCalculateSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String unitStr = editTextUnits.getText().toString().trim();

                if (TextUtils.isEmpty(unitStr)) {
                    editTextUnits.setError("Please enter electricity units (kWh)");
                    editTextUnits.requestFocus();
                    return;
                }

                double units;
                try {
                    units = Double.parseDouble(unitStr);
                } catch (NumberFormatException e) {
                    editTextUnits.setError("Invalid number format");
                    return;
                }

                if (units < 1 || units > 1000) {
                    editTextUnits.setError("Units must be between 1 and 1000 kWh");
                    editTextUnits.requestFocus();
                    return;
                }

                String month = spinnerMonth.getSelectedItem().toString();
                double totalCharges = BillCalculator.calculateTotalCharges(units);
                double finalCost = BillCalculator.calculateFinalCost(totalCharges, selectedRebate);

                // Display results on the same page
                textTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
                textFinalCost.setText(String.format(Locale.US, "Final Cost (After Rebate): RM %.2f", finalCost));

                // Save to local SQLite database
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put("month", month);
                values.put("unit", units);
                values.put("total_charges", totalCharges);
                values.put("rebate", (double) selectedRebate);
                values.put("final_cost", finalCost);

                long result = db.insert("bills", null, values);
                if (result != -1) {
                    Toast.makeText(MainActivity.this, "Bill calculated & saved to database!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to save record.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Open ListView History Page
        btnViewHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, BillListActivity.class));
            }
        });

        // Open About Page
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
            }
        });
    }
}