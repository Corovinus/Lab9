package com.example.lab9;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        ListView lv = findViewById(R.id.lvHistory);
        Button btnClear = findViewById(R.id.btnClear);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, HistoryStore.list(this));
        lv.setAdapter(adapter);

        btnClear.setOnClickListener(v -> {
            HistoryStore.clear(this);
            adapter.clear();
            adapter.addAll(HistoryStore.list(this));
            adapter.notifyDataSetChanged();
        });
    }
}
