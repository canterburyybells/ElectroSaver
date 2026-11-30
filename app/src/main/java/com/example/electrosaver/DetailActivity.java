package com.example.electrosaver;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Arrays;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private Spinner spinnerDetailMonth;
    private EditText etDetailUnits, etDetailRebate;
    private TextView tvDetailTotalCharges, tvDetailFinalCost;
    private DatabaseHelper dbHelper;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        etDetailRebate = findViewById(R.id.etDetailRebate);
        tvDetailTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);
        Button btnUpdate = findViewById(R.id.btnUpdateRecord);
        Button btnDelete = findViewById(R.id.btnDeleteRecord);

        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerDetailMonth.setAdapter(adapter);

        BillRecord record = dbHelper.getBillById(billId);
        if (record != null) {
            int monthIdx = Arrays.asList(months).indexOf(record.getMonth());
            if (monthIdx >= 0) spinnerDetailMonth.setSelection(monthIdx);
            etDetailUnits.setText(String.valueOf(record.getUnits()));
            etDetailRebate.setText(String.valueOf(record.getRebatePercent()));
            tvDetailTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", record.getTotalCharges()));
            tvDetailFinalCost.setText(String.format(Locale.US, "Final Cost (After Rebate): RM %.2f", record.getFinalCost()));
        }

        btnUpdate.setOnClickListener(v -> {
            String uStr = etDetailUnits.getText().toString().trim();
            String rStr = etDetailRebate.getText().toString().trim();
            if (uStr.isEmpty() || rStr.isEmpty()) {
                Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            int units = Integer.parseInt(uStr);
            double rebate = Double.parseDouble(rStr);
            if (units < 1 || units > 1000 || rebate < 0 || rebate > 5) {
                Toast.makeText(this, "Units must be 1–1000 and Rebate 0–5%", Toast.LENGTH_SHORT).show();
                return;
            }

            String month = spinnerDetailMonth.getSelectedItem().toString();
            double totalCharges = MainActivity.calculateTariffCharges(units);
            double finalCost = totalCharges - (totalCharges * (rebate / 100.0));

            dbHelper.updateBill(billId, month, units, totalCharges, rebate, finalCost);
            Toast.makeText(this, "Record updated!", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnDelete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this bill record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBill(billId);
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}