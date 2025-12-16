package com.example.myapplication.ui.admission;

import android.os.Bundle;
import android.util.Log;
import android.view.View; // Thêm import
import android.widget.ImageButton;
import android.widget.LinearLayout; // Thêm import
import android.widget.TextView; // Thêm import
import android.widget.Toast; // Thêm import

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.FeeAdapter;
import java.util.ArrayList; // Thêm import

public class FeeActivity extends AppCompatActivity {

    private static final String TAG = "FeeActivity";
    private String schoolId ;
    private FeeViewModel viewModel;
    private RecyclerView rvFees;
    private FeeAdapter adapter;

    private TextView tvEmptyMessage;
    private LinearLayout feeHeader;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fee);

        viewModel = new ViewModelProvider(this).get(FeeViewModel.class);

        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        feeHeader = findViewById(R.id.feeHeader);

        setupToolbar();
        setupRecyclerView();
        observeViewModel();

        schoolId = getIntent().getStringExtra("truong_code");

        if (schoolId != null && !schoolId.isEmpty()) {
            Log.i(TAG, "Requesting fees for schoolId: " + schoolId);
            viewModel.loadMajorFees(schoolId);
        } else {
            Log.e(TAG, "ERROR: No schoolId provided in Intent.");
            Toast.makeText(this, "Lỗi: Không tìm thấy ID trường", Toast.LENGTH_SHORT).show();

            tvEmptyMessage.setText("Lỗi: Không tìm thấy ID trường.");
            tvEmptyMessage.setVisibility(View.VISIBLE);
            rvFees.setVisibility(View.GONE);
            feeHeader.setVisibility(View.GONE);
        }
    }

    private void setupToolbar() {
        ImageButton back = findViewById(R.id.viewTopbar).findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        rvFees = findViewById(R.id.rvFees);
        rvFees.setLayoutManager(new LinearLayoutManager(this));
    }

    private void observeViewModel() {
        viewModel.getMajorFeeList().observe(this, majorFees -> {

            if (majorFees != null && !majorFees.isEmpty()) {

                Log.d(TAG, "✅ Observer received " + majorFees.size() + " majors.");

                tvEmptyMessage.setVisibility(View.GONE);
                rvFees.setVisibility(View.VISIBLE);
                feeHeader.setVisibility(View.VISIBLE);

                adapter = new FeeAdapter(majorFees, item -> {
                    startActivity(FeeDetailActivity.newIntent(
                            FeeActivity.this,
                            schoolId,
                            item.getMaNganh(),
                            item.getTenNganh()
                    ));
                    Log.d(TAG, "Clicked on: " + item.getTenNganh());
                });
                rvFees.setAdapter(adapter);

            } else {
                Log.w(TAG, "⚠️ Observer received a null or empty list.");

                tvEmptyMessage.setVisibility(View.VISIBLE);
                rvFees.setVisibility(View.GONE);
                feeHeader.setVisibility(View.GONE);

                rvFees.setAdapter(new FeeAdapter(new ArrayList<>(), item -> {}));
            }
        });
    }
}