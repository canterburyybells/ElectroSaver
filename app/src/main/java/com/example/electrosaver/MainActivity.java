package com.example.electrosaver;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etUnits;
    private TextView tvDefaultMonth, tvResultHeader, tvTierBreakdown, tvTotalCharges, tvRebateApplied, tvFinalCost, tvSavedBadge;
    private DatabaseHelper dbHelper;
    private String currentMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        tvDefaultMonth = findViewById(R.id.tvDefaultMonth);
        etUnits = findViewById(R.id.etUnits);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnClear = findViewById(R.id.btnClear);

        tvResultHeader = findViewById(R.id.tvResultHeader);
        tvTierBreakdown = findViewById(R.id.tvTierBreakdown);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvRebateApplied = findViewById(R.id.tvRebateApplied);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        tvSavedBadge = findViewById(R.id.tvSavedBadge);

        currentMonth = new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(new Date());
        tvDefaultMonth.setText("📅 Month: " + currentMonth);

        btnCalculate.setOnClickListener(v -> calculateAndSave());

        btnClear.setOnClickListener(v -> {
            etUnits.setText("");
            etUnits.setError(null);
            tvResultHeader.setText("Bill Breakdown (Ready)");
            tvTierBreakdown.setText("• First 200 kWh (21.8 sen): RM 0.00\n• Next 100 kWh (33.4 sen): RM 0.00\n• Next 300 kWh (51.6 sen): RM 0.00\n• Above 600 kWh (54.6 sen): RM 0.00");
            tvTotalCharges.setText("Total Tariff Charges: RM 0.00");
            tvRebateApplied.setText("Auto Rebate (0.0%): -RM 0.00");
            tvFinalCost.setText("RM 0.00");
            tvSavedBadge.setVisibility(View.INVISIBLE);
        });

        NavHelper.setupBottomNav(this, 1);
    }

    private void calculateAndSave() {
        String unitsStr = etUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            etUnits.setError("Please enter electricity units (1 - 1000 kWh)");
            return;
        }

        int units = Integer.parseInt(unitsStr);
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }

        // Calculate individual blocks for visual breakdown
        int b1Units = Math.min(units, 200);
        int b2Units = units > 200 ? Math.min(units - 200, 100) : 0;
        int b3Units = units > 300 ? Math.min(units - 300, 300) : 0;
        int b4Units = units > 600 ? (units - 600) : 0;

        double b1Cost = b1Units * 0.218;
        double b2Cost = b2Units * 0.334;
        double b3Cost = b3Units * 0.516;
        double b4Cost = b4Units * 0.546;

        double totalCharges = b1Cost + b2Cost + b3Cost + b4Cost;
        double rebatePercent = getAutoRebatePercent(units);
        double rebateAmount = totalCharges * (rebatePercent / 100.0);
        double finalCost = totalCharges - rebateAmount;

        tvResultHeader.setText("Bill Breakdown (" + units + " kWh)");
        tvTierBreakdown.setText(String.format(Locale.US,
                "• First %d kWh (21.8 sen): RM %.2f\n• Next %d kWh (33.4 sen): RM %.2f\n• Next %d kWh (51.6 sen): RM %.2f\n• Above 600 (%d kWh @ 54.6 sen): RM %.2f",
                b1Units, b1Cost, b2Units, b2Cost, b3Units, b3Cost, b4Units, b4Cost));
        tvTotalCharges.setText(String.format(Locale.US, "Total Tariff Charges: RM %.2f", totalCharges));
        tvRebateApplied.setText(String.format(Locale.US, "Auto Rebate (%.1f%%): -RM %.2f", rebatePercent, rebateAmount));
        tvFinalCost.setText(String.format(Locale.US, "RM %.2f", finalCost));
        tvSavedBadge.setVisibility(View.VISIBLE);

        dbHelper.addBill(currentMonth, units, totalCharges, rebatePercent, finalCost);
        Toast.makeText(this, "Calculated & saved for " + currentMonth, Toast.LENGTH_SHORT).show();
    }

    public static double getAutoRebatePercent(int units) {
        if (units <= 200) return 5.0;
        else if (units <= 300) return 3.0;
        else return 1.0;
    }

    public static double calculateTariffCharges(int units) {
        double total = 0.0;
        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            total = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else {
            total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }
        return total;
    }
}