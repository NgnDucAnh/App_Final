package com.example.myapplication.ui.sinhvien.hoatdongsinhvien;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;

import java.util.ArrayList;
import java.util.List;

public class HoatDongSinhVienActivity extends AppCompatActivity {
    private HoatDongSinhVienViewModel viewModel;
    private HoatDongSinhVienAdapter adapter;

    private String truongCode;


    private final List<ItemHoatDongSinhVien> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hoatdongsinhvien);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());


        RecyclerView recyclerView = findViewById(R.id.rvHoatDongSinhVien);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HoatDongSinhVienAdapter(items, this);
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(HoatDongSinhVienViewModel.class);

        viewModel.getHDSVList().observe(this, newItems -> {
            items.clear();
            items.addAll(newItems);
            adapter.notifyDataSetChanged();
        });

        truongCode = getIntent().getStringExtra("truong_code");

        viewModel.loadData(truongCode);
    }
}