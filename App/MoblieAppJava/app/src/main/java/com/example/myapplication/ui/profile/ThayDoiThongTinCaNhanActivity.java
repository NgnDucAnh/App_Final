package com.example.myapplication.ui.profile;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.R;

import org.json.JSONException;
import org.json.JSONObject;

public class ThayDoiThongTinCaNhanActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView btnDone;
    private EditText etUsername, etDob, etPhone, etAddress;
    private ProfileViewModel profileViewModel;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thaydoithongtincanhan);

        btnBack = findViewById(R.id.topBar).findViewById(R.id.btnBack);
        btnDone = findViewById(R.id.topBar).findViewById(R.id.textDone);


        etUsername = findViewById(R.id.editUserName);
        etDob = findViewById(R.id.editDOB);
        etPhone = findViewById(R.id.editMobileNumber);
        etAddress = findViewById(R.id.editLocation);

        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        userEmail = prefs.getString("user_email", null);

        if (userEmail == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin đăng nhập.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        String userDataString = getIntent().getStringExtra("USER_DATA");
        if (userDataString != null) {
            try {
                JSONObject userData = new JSONObject(userDataString);
                etUsername.setText(userData.optString("username"));
                etDob.setText(userData.optString("dateOfBirth"));
                etPhone.setText(userData.optString("phoneNumber"));
                etAddress.setText(userData.optString("address"));
            } catch (JSONException e) {
                Toast.makeText(this, "Lỗi parse dữ liệu người dùng.", Toast.LENGTH_SHORT).show();
            }
        }

        setupObservers();

        btnBack.setOnClickListener(v -> finish());
        btnDone.setOnClickListener(v -> saveProfile());
    }

    private void setupObservers() {
        profileViewModel.getUpdateResult().observe(this, message -> {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            finish();
        });

        profileViewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, "Lỗi: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveProfile() {
        String username = etUsername.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();


        profileViewModel.saveUserProfile(userEmail, username, dob, phone, address);
    }
}
