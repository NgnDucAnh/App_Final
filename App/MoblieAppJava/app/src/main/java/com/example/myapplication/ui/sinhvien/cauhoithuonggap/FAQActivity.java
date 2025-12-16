package com.example.myapplication.ui.sinhvien.cauhoithuonggap;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;

public class FAQActivity extends AppCompatActivity {

    private FAQViewModel faqViewModel;
    private FAQAdapter adapter;

    private String truongCode;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faq);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.faq_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FAQAdapter();
        recyclerView.setAdapter(adapter);


        faqViewModel = new ViewModelProvider(this).get(FAQViewModel.class);


        faqViewModel.getFaqList().observe(this, faqItems -> {
            adapter.submitList(faqItems);
        });

        truongCode = getIntent().getStringExtra("truong_code");


        faqViewModel.loadData(truongCode);
    }
}
