package com.example.individual_amir;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.database.Cursor;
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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.Locale;

public class BillDetailActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText editDetailUnits;
    SeekBar seekBarDetailRebate;
    TextView textDetailRebateLabel, textDetailTotalCharges, textDetailFinalCost;
    Button btnUpdateBill, btnDeleteBill, btnBackDetail;

    DataHelper dbHelper;
    int billId;
    int selectedRebate = 0;
    String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);
        setTitle("Bill Details");

        dbHelper = new DataHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        editDetailUnits = findViewById(R.id.editDetailUnits);
        seekBarDetailRebate = findViewById(R.id.seekBarDetailRebate);
        textDetailRebateLabel = findViewById(R.id.textDetailRebateLabel);
        textDetailTotalCharges = findViewById(R.id.textDetailTotalCharges);
        textDetailFinalCost = findViewById(R.id.textDetailFinalCost);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnBackDetail = findViewById(R.id.btnBackDetail);

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months);
        spinnerDetailMonth.setAdapter(monthAdapter);

        seekBarDetailRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedRebate = progress;
                textDetailRebateLabel.setText("Rebate Percentage: " + selectedRebate + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        loadBillDetails();
        // Update Record
        btnUpdateBill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String unitStr = editDetailUnits.getText().toString().trim();
                if (TextUtils.isEmpty(unitStr)) {
                    editDetailUnits.setError("Please enter units");
                    return;
                }
                double units = Double.parseDouble(unitStr);
                if (units < 1 || units > 1000) {
                    editDetailUnits.setError("Units must be between 1 and 1000 kWh");
                    return;
                }

                String updatedMonth = spinnerDetailMonth.getSelectedItem().toString();
                double totalCharges = BillCalculator.calculateTotalCharges(units);
                double finalCost = BillCalculator.calculateFinalCost(totalCharges, selectedRebate);

                SQLiteDatabase db = dbHelper.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put("month", updatedMonth);
                values.put("unit", units);
                values.put("total_charges", totalCharges);
                values.put("rebate", (double) selectedRebate);
                values.put("final_cost", finalCost);

                db.update("bills", values, "id = ?", new String[]{String.valueOf(billId)});
                Toast.makeText(BillDetailActivity.this, "Bill record updated!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        // Delete Record with Confirmation Dialog
        btnDeleteBill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(BillDetailActivity.this)
                        .setTitle("Delete Bill")
                        .setMessage("Are you sure you want to delete this record?")
                        .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                SQLiteDatabase db = dbHelper.getWritableDatabase();
                                db.delete("bills", "id = ?", new String[]{String.valueOf(billId)});
                                Toast.makeText(BillDetailActivity.this, "Record deleted", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        btnBackDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadBillDetails() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM bills WHERE id = ?", new String[]{String.valueOf(billId)});

        if (cursor.moveToFirst()) {
            String month = cursor.getString(1);
            double unit = cursor.getDouble(2);
            double totalCharges = cursor.getDouble(3);
            int rebate = (int) cursor.getDouble(4);
            double finalCost = cursor.getDouble(5);

            int monthIndex = Arrays.asList(months).indexOf(month);
            if (monthIndex >= 0) {
                spinnerDetailMonth.setSelection(monthIndex);
            }

            editDetailUnits.setText(String.valueOf(unit));
            selectedRebate = rebate;
            seekBarDetailRebate.setProgress(rebate);
            textDetailRebateLabel.setText("Rebate Percentage: " + rebate + "%");
            textDetailTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
            textDetailFinalCost.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));
        }
        cursor.close();
    }
}