package com.example.myapplication.ui.admission;

import android.os.Bundle;
import android.util.Log;
import android.view.View; // Thêm import
import android.widget.ImageButton;
import android.widget.TextView; // Thêm import
import android.widget.Toast; // Thêm import

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.PartnersAdapter;
import java.util.ArrayList; // Thêm import

public class PartnersActivity extends AppCompatActivity {

    private static final String TAG = "PartnersActivity";
    private PartnersViewModel viewModel;
    private RecyclerView rvPartners;
    private PartnersAdapter adapter;

    private TextView tvEmptyMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_partners);

        viewModel = new ViewModelProvider(this).get(PartnersViewModel.class);

        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);

        setupToolbar();
        setupRecyclerView();
        observeViewModel();

        String schoolId = getIntent().getStringExtra("truong_code");

        if (schoolId != null && !schoolId.isEmpty()) {
            Log.i(TAG, "Requesting partners for schoolId: " + schoolId);
            viewModel.loadPartners(schoolId);
        } else {
            Log.e(TAG, "ERROR: No schoolId provided in Intent.");
            Toast.makeText(this, "Lỗi: Không tìm thấy ID trường", Toast.LENGTH_SHORT).show();

            tvEmptyMessage.setText("Lỗi: Không tìm thấy ID trường.");
            tvEmptyMessage.setVisibility(View.VISIBLE);
            rvPartners.setVisibility(View.GONE);
        }
    }

    private void setupToolbar() {
        ImageButton back = findViewById(R.id.viewTopbar).findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        rvPartners = findViewById(R.id.rvPartners);
        rvPartners.setLayoutManager(new LinearLayoutManager(this));
    }

    private void observeViewModel() {
        viewModel.getPartnersList().observe(this, partners -> {
            if (partners != null && !partners.isEmpty()) {
                Log.d(TAG, "Observer received " + partners.size() + " partners.");

                tvEmptyMessage.setVisibility(View.GONE);
                rvPartners.setVisibility(View.VISIBLE);

                adapter = new PartnersAdapter(partners, (p, pos) -> {
                    Log.d(TAG, "Clicked on: " + p.name);
                });
                rvPartners.setAdapter(adapter);

            } else {
                Log.w(TAG, "⚠️ Observer received a null or empty list.");

                tvEmptyMessage.setVisibility(View.VISIBLE);
                rvPartners.setVisibility(View.GONE);

                rvPartners.setAdapter(new PartnersAdapter(new ArrayList<>(), (p, pos) -> {}));
            }
        });
    }
}