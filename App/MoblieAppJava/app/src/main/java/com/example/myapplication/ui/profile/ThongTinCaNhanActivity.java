package com.example.myapplication.ui.profile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.R;

import org.json.JSONObject;

public class ThongTinCaNhanActivity extends AppCompatActivity {
    private ImageButton btnBack;
    private TextView textName, textNameProfile , textLocationProfile, textMobileNumberProfile, textDOB;
    private ProfileViewModel profileViewModel;
    private String userEmail;
    private JSONObject currentUserData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thongtincanhan);


        btnBack = findViewById(R.id.topBar).findViewById(R.id.btnBack);
        textName = findViewById(R.id.textName);
        textNameProfile = findViewById(R.id.textNameProfile);
        textDOB = findViewById(R.id.textDOB);
        textLocationProfile = findViewById(R.id.textLocationProfile);
        textMobileNumberProfile = findViewById(R.id.textMobileNumberProfile);
        TextView editButton = findViewById(R.id.textEditProfile);

        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        userEmail = prefs.getString("user_email", null);

        if (userEmail == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin đăng nhập.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupObservers();

        btnBack.setOnClickListener(v -> finish());

        editButton.setOnClickListener(v -> {
            if (currentUserData != null) {
                Intent intent = new Intent(this, ThayDoiThongTinCaNhanActivity.class);
                intent.putExtra("USER_DATA", currentUserData.toString());
                startActivity(intent);
            } else {
                Toast.makeText(this, "Đang tải dữ liệu, vui lòng thử lại sau giây lát.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (userEmail != null) {
            profileViewModel.loadUserProfile(userEmail);
        }
    }

    private void setupObservers() {
        profileViewModel.getUserProfile().observe(this, userData -> {
            if (userData != null) {
                currentUserData = userData;
                textName.setText(userData.optString("username", "Chưa cập nhật"));
                textDOB.setText(userData.optString("dateOfBirth", "Chưa cập nhật"));
                textNameProfile.setText(userData.optString("username", "N/A"));
                textLocationProfile.setText(userData.optString("address", "Chưa cập nhật"));
                textMobileNumberProfile.setText(userData.optString("phoneNumber", "Chưa cập nhật"));
            }
        });

        profileViewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, "Lỗi: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
