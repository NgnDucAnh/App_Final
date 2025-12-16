package com.example.myapplication.ui.truong;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.myapplication.R;
import com.example.myapplication.adapter.AnhAdapter;
import com.example.myapplication.model.Truong;
import com.example.myapplication.ui.home.HomeViewModel;
import com.example.myapplication.ui.truong.Program.AllProgramActivity;


import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class TruongDetailActivity extends AppCompatActivity {

    private static final String TAG = "TruongDetailActivity";
    private static final String FAVOURITE_BASE_URL = "http://10.0.2.2:3000/users/favourites";

    private TextView tvTen, tvMoTa, tvHocPhi, tvDanhGia, tvFeature, tvEnvironment, tvNetworking, tvTeaching;
    private RecyclerView rvAnh;
    private ImageButton btnBack;
    private ImageButton btnLike;
    private Button btnDetail;
    private HomeViewModel viewModel;
    private Truong currentTruong;
    private boolean isFavourite = false;
    private RequestQueue requestQueue;
    private String truongCode;
    private String userEmail;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_truong_detail);

        initViews();
        setupRequestQueue();
        setupToolbar();
        setupProgramsButton();

        rvAnh.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        truongCode = getIntent().getStringExtra("truong_code");
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        userEmail = prefs.getString("user_email", null);

        viewModel.getTruongList().observe(this, list -> {
            if (list == null || truongCode == null) return;
            for (Truong t : list) {
                if (t.getCode().equalsIgnoreCase(truongCode)) {
                    Log.d(TAG, "Đã lấy được trường: " + t.getTen());
                    currentTruong = t;
                    bindSchoolData(t);
                    fetchFavouriteStatus();
                    break;
                }
            }
        });
    }

    private void initViews() {
        tvTen = findViewById(R.id.tvTenTruong);
        tvMoTa = findViewById(R.id.tvMoTa);
        tvHocPhi = findViewById(R.id.tvHocPhi);
        tvDanhGia = findViewById(R.id.tvDanhGia);
        rvAnh = findViewById(R.id.rvAnh);
        tvFeature = findViewById(R.id.feature);
        tvEnvironment = findViewById(R.id.environment);
        tvNetworking = findViewById(R.id.networking);
        tvTeaching = findViewById(R.id.teaching);
        btnBack = findViewById(R.id.viewTopbar).findViewById(R.id.btnBack);
        btnDetail = findViewById(R.id.btnDetail);
        btnLike = findViewById(R.id.btnLike);
        updateLikeIcon();

        btnLike.setOnClickListener(v -> {
            if (currentTruong == null) return;
            if (userEmail == null || userEmail.isEmpty()) {
                Toast.makeText(this, "Vui lòng đăng nhập để thêm trường vào yêu thích.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (isFavourite) {
                removeFavourite();
            } else {
                addFavourite();
            }
        });
    }

    private void setupToolbar() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupProgramsButton() {
        btnDetail.setOnClickListener(v -> {
            String code = getIntent().getStringExtra("truong_code");
            Intent intent = new Intent(TruongDetailActivity.this, AllProgramActivity.class);
            intent.putExtra("truong_code", code);
            startActivity(intent);
        });
    }

    private void setupRequestQueue() {
        requestQueue = Volley.newRequestQueue(this);
    }

    private void bindSchoolData(Truong t) {
        tvTen.setText(t.getTen());
        tvMoTa.setText(t.getMoTa());
        tvHocPhi.setText(t.getHocPhi());
        tvDanhGia.setText(String.valueOf(t.getRating()));
        rvAnh.setAdapter(new AnhAdapter(this, t.getDsAnh()));
        tvFeature.setText(t.getHighlight());
        tvTeaching.setText(t.getTeaching_method());
        tvNetworking.setText(t.getNetwork());
        tvEnvironment.setText(t.getEnvironment());
    }

    private void fetchFavouriteStatus() {
        if (userEmail == null || truongCode == null) {
            updateLikeIcon();
            return;
        }
        String url = FAVOURITE_BASE_URL + "/status?email=" + Uri.encode(userEmail) + "&schoolId=" + Uri.encode(truongCode);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    isFavourite = response.optBoolean("isFavourite", false);
                    updateLikeIcon();
                },
                error -> {
                    Log.e(TAG, "fetchFavouriteStatus: ", error);
                    updateLikeIcon();
                });
        request.setTag(TAG);
        requestQueue.add(request);
    }

    private void addFavourite() {
        if (currentTruong == null) return;
        JSONObject body = new JSONObject();
        try {
            body.put("email", userEmail);
            body.put("schoolId", currentTruong.getCode());
            body.put("schoolName", currentTruong.getTen());
            body.put("location", currentTruong.getDiachi());
            body.put("imageUrl", resolveImageUrl(currentTruong));
        } catch (JSONException e) {
            Log.e(TAG, "addFavourite: JSON error", e);
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, FAVOURITE_BASE_URL, body,
                response -> {
                    isFavourite = true;
                    updateLikeIcon();
                    Toast.makeText(this, "Đã thêm vào yêu thích.", Toast.LENGTH_SHORT).show();
                },
                error -> handleVolleyError("Không thể thêm vào yêu thích.", error));
        request.setTag(TAG);
        requestQueue.add(request);
    }

    private void removeFavourite() {
        if (userEmail == null || currentTruong == null) return;

        String url = FAVOURITE_BASE_URL + "?email=" + Uri.encode(userEmail)
                + "&schoolId=" + Uri.encode(currentTruong.getCode());

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, null,
                response -> {
                    isFavourite = false;
                    updateLikeIcon();
                    Toast.makeText(this, "Đã xóa khỏi yêu thích.", Toast.LENGTH_SHORT).show();
                },
                error -> handleVolleyError("Không thể xóa khỏi yêu thích.", error));
        request.setTag(TAG);
        requestQueue.add(request);
    }

    private void updateLikeIcon() {
        if (btnLike == null) return;
        btnLike.setImageResource(isFavourite ? R.drawable.ic_like_filled : R.drawable.ic_like_outline);
    }

    private String resolveImageUrl(Truong truong) {
        if (truong.getHinhAnhResId() != null && !truong.getHinhAnhResId().isEmpty()) {
            return truong.getHinhAnhResId();
        }
        List<String> images = truong.getDsAnh();
        if (images != null && !images.isEmpty()) {
            return images.get(0);
        }
        return "";
    }

    private void handleVolleyError(String fallbackMessage, VolleyError error) {
        Log.e(TAG, "Volley error", error);
        Toast.makeText(this, fallbackMessage, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(TAG);
            requestQueue.stop();
        }
    }
}
