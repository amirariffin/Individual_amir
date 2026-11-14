package com.example.individual_amir;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class BillListActivity extends AppCompatActivity {

    ListView listViewBills;
    TextView textEmptyNotice;
    Button btnBackFromList;
    DataHelper dbHelper;
    ArrayList<Integer> billIds;
    ArrayList<String> displayItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);
        setTitle("Saved Bills History");

        dbHelper = new DataHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        textEmptyNotice = findViewById(R.id.textEmptyNotice);
        btnBackFromList = findViewById(R.id.btnBackFromList);

        btnBackFromList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Clicking an item opens the Detail/Edit/Delete Activity
        listViewBills.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                int selectedBillId = billIds.get(position);
                Intent intent = new Intent(BillListActivity.this, BillDetailActivity.class);
                intent.putExtra("BILL_ID", selectedBillId);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBillsList();
    }

    private void loadBillsList() {
        billIds = new ArrayList<>();
        displayItems = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, month, final_cost FROM bills ORDER BY id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String month = cursor.getString(1);
                double finalCost = cursor.getDouble(2);

                billIds.add(id);
                // Display Month and Final Cost ONLY as required
                displayItems.add(String.format(Locale.US, "%s  —  RM %.2f", month, finalCost));
            } while (cursor.moveToNext());
            textEmptyNotice.setText("Tap any record to view full details, edit, or delete.");
        } else {
            textEmptyNotice.setText("No saved bills yet. Go back and calculate a bill first.");
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, displayItems);
        listViewBills.setAdapter(adapter);
    }
}