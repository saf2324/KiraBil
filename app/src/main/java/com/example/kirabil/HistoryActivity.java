package com.example.kirabil;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView textEmpty;
    private TextView textTotalRecords;
    private TextView textTotalCost;
    private EditText editSearchBill;
    private Spinner spinnerFilterMonth;

    private DatabaseHelper databaseHelper;
    private ArrayList<Bill> billList;
    private ArrayList<Bill> allBillList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);
        textEmpty = findViewById(R.id.textEmpty);
        textTotalRecords = findViewById(R.id.textTotalRecords);
        textTotalCost = findViewById(R.id.textTotalCost);
        editSearchBill = findViewById(R.id.editSearchBill);
        spinnerFilterMonth = findViewById(R.id.spinnerFilterMonth);

        databaseHelper = new DatabaseHelper(this);
        allBillList = new ArrayList<>();
        billList = new ArrayList<>();

        setupFilter();
        loadBillHistory();
        setupSearch();

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            Bill selectedBill = billList.get(position);

            android.content.Intent intent = new android.content.Intent(
                    HistoryActivity.this,
                    BillDetailsActivity.class
            );

            intent.putExtra("BILL_ID", selectedBill.id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            loadBillHistory();
        }
    }

    private void setupFilter() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.history_filter_months,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerFilterMonth.setAdapter(adapter);

        spinnerFilterMonth.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        filterBills(editSearchBill.getText().toString());
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    private void loadBillHistory() {
        allBillList = new ArrayList<>();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    Bill bill = new Bill();

                    bill.id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );

                    bill.month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    bill.usage = cursor.getInt(
                            cursor.getColumnIndexOrThrow("usage")
                    );

                    bill.rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow("rebate")
                    );

                    bill.finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost")
                    );

                    allBillList.add(bill);
                }
            } finally {
                cursor.close();
            }
        }

        filterBills(editSearchBill.getText().toString());
    }

    private void setupSearch() {
        editSearchBill.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                filterBills(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void filterBills(String query) {
        billList = new ArrayList<>();

        String searchText = query.trim().toLowerCase(Locale.ROOT);

        String selectedMonth = spinnerFilterMonth.getSelectedItem() == null
                ? "All Months"
                : spinnerFilterMonth.getSelectedItem().toString();

        double totalCost = 0;

        for (Bill bill : allBillList) {

            boolean matchesSearch = bill.month
                    .toLowerCase(Locale.ROOT)
                    .contains(searchText);

            boolean matchesMonth = selectedMonth.equals("All Months")
                    || bill.month.equalsIgnoreCase(selectedMonth);

            if (matchesSearch && matchesMonth) {
                billList.add(bill);
                totalCost += bill.finalCost;
            }
        }

        textTotalRecords.setText(String.valueOf(billList.size()));

        textTotalCost.setText(
                String.format(Locale.US, "RM%.2f", totalCost)
        );

        BillAdapter adapter = new BillAdapter();
        listViewBills.setAdapter(adapter);

        if (billList.isEmpty()) {
            textEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);

            if (allBillList.isEmpty()) {
                textEmpty.setText("No bill records found");
            } else {
                textEmpty.setText("No matching bills found");
            }
        } else {
            textEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
        }
    }

    private static class Bill {
        int id;
        String month;
        int usage;
        int rebate;
        double finalCost;
    }

    private class BillAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return billList.size();
        }

        @Override
        public Object getItem(int position) {
            return billList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return billList.get(position).id;
        }

        @Override
        public View getView(
                int position,
                View convertView,
                ViewGroup parent
        ) {
            View view = convertView;

            if (view == null) {
                view = LayoutInflater.from(HistoryActivity.this)
                        .inflate(R.layout.item_bill, parent, false);
            }

            Bill bill = billList.get(position);

            TextView textBillMonth = view.findViewById(R.id.textBillMonth);
            TextView textBillCost = view.findViewById(R.id.textBillCost);

            textBillMonth.setText(bill.month);

            textBillCost.setText(
                    String.format(Locale.US, "RM%.2f", bill.finalCost)
            );

            return view;
        }
    }
}
