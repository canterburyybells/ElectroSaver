package com.example.electrosaver;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView tvRecordCount;
    private DatabaseHelper dbHelper;
    private List<BillRecord> billList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Saved Bill History");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        tvRecordCount = findViewById(R.id.tvRecordCount);

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            BillRecord selected = billList.get(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("BILL_ID", selected.getId());
            startActivity(intent);
        });
        NavHelper.setupBottomNav(this, 2);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billList = dbHelper.getAllBills();
        tvRecordCount.setText("SAVED MONTHLY RECORDS (" + billList.size() + ")");

        ArrayAdapter<BillRecord> adapter = new ArrayAdapter<BillRecord>(this, R.layout.list_item_bill, billList) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_bill, parent, false);
                }
                BillRecord record = getItem(position);
                TextView tvMonth = convertView.findViewById(R.id.tvItemMonth);
                TextView tvCost = convertView.findViewById(R.id.tvItemFinalCost);

                if (record != null) {
                    tvMonth.setText(record.getMonth());
                    tvCost.setText(String.format(Locale.US, "RM %.2f", record.getFinalCost()));
                }
                return convertView;
            }
        };
        listViewBills.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}