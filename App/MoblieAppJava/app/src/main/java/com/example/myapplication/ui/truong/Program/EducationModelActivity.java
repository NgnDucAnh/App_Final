package com.example.myapplication.ui.truong.Program;

import android.content.Intent;
import android.os.Bundle;

import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.ui.admission.AdmissionPolicyActivity;

public class EducationModelActivity extends AppCompatActivity {
    private ImageButton btnBack;
    private LinearLayout chinhquy, vuahocvualam,tuxa;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mohinhdaotao);
        btnBack = findViewById(R.id.viewTopbar).findViewById(R.id.btnBack);
        vuahocvualam = findViewById(R.id.vuahocvualam);
        chinhquy = findViewById(R.id.chinhquy);

        String truongCode = getIntent().getStringExtra("truong_code");
        chinhquy.setOnClickListener(v->{
            Intent intent = new Intent(this, AdmissionPolicyActivity.class);
            startActivity(intent);
        });
        vuahocvualam.setOnClickListener(v->{
            Intent intent = new Intent(this,EducationModeDetailActivity.class);
            intent.putExtra("truong_code",truongCode);
            intent.putExtra("data","mohinh" );
            startActivity(intent);

        });
        tuxa = findViewById(R.id.tuxa);
        tuxa.setOnClickListener(v->{
            Intent intent = new Intent(this, EducationModeDetailActivity.class);
            intent.putExtra("truong_code",truongCode);
            intent.putExtra("data","tuxa" );
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> finish());

    }
}
