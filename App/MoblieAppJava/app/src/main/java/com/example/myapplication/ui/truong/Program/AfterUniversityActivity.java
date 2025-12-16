package com.example.myapplication.ui.truong.Program;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;


import com.example.myapplication.R;

public class AfterUniversityActivity extends AppCompatActivity {
    private ImageButton btnBack;
    private LinearLayout thacsi,tiensi;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saudaihoc);
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        thacsi = findViewById(R.id.thacsi);
        tiensi = findViewById(R.id.tiensi);
        String truongCode = getIntent().getStringExtra("truong_code");
        Log.d("after", truongCode);

        thacsi.setOnClickListener(v ->{
            Intent intent = new Intent(this, EducationModeDetailActivity.class);
            intent.putExtra("truong_code",truongCode);
            intent.putExtra("data","thacsi");
            startActivity(intent);

        });
        tiensi.setOnClickListener(v ->{
            Intent intent = new Intent(this, EducationModeDetailActivity.class);
            intent.putExtra("truong_code",truongCode);
            intent.putExtra("data","tiensi");
            startActivity(intent);
        });


    }
}
