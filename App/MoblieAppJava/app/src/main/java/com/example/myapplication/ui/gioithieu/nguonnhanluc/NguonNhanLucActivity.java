package com.example.myapplication.ui.gioithieu.nguonnhanluc;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;

public class NguonNhanLucActivity extends AppCompatActivity {
    private NguonNhanLucViewModel viewModel;
    private TextView descriptionTextView;
    private ImageView imageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nguonnhanluc);


        descriptionTextView = findViewById(R.id.textNguonNhanLuc);
        imageView = findViewById(R.id.imageNguonNhanLuc);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());


        viewModel = new ViewModelProvider(this).get(NguonNhanLucViewModel.class);


        viewModel.getNguonNhanLucData().observe(this, item -> {
            if (item != null) {
                descriptionTextView.setText(item.getDescription());
                if (!item.getImageUrl().isEmpty()) {
                    Glide.with(this)
                            .load(item.getImageUrl())
                            .into(imageView);
                }
            } else {
                Toast.makeText(this, "Không tìm thấy dữ liệu nguồn nhân lực", Toast.LENGTH_SHORT).show();
            }
        });


        String schoolId = getIntent().getStringExtra("truong_code");
        viewModel.loadData(schoolId);
    }
}