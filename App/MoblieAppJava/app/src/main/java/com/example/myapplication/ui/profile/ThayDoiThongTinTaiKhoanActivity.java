package com.example.myapplication.ui.profile;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.R;

public class ThayDoiThongTinTaiKhoanActivity extends AppCompatActivity {

    private AccountViewModel accountViewModel;
    private EditText etCurrentPassword, etNewPassword, etConfirmPassword;
    private Button btnSavePassword;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thaydoithongtintaikhoan);


        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        // Lấy email người dùng từ SharedPreferences
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        userEmail = prefs.getString("user_email", null);

        if (userEmail == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin đăng nhập.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Ánh xạ Views
        etCurrentPassword = findViewById(R.id.input_current_password);
        etNewPassword = findViewById(R.id.input_new_password);
        etConfirmPassword = findViewById(R.id.input_confirm_password);
        btnSavePassword = findViewById(R.id.button_save_password);
        ImageButton btnBack = findViewById(R.id.topBar).findViewById(R.id.btnBack);

        // Thiết lập Listeners
        btnBack.setOnClickListener(v -> finish());
        btnSavePassword.setOnClickListener(v -> handleChangePassword());

        // Lắng nghe kết quả từ ViewModel
        setupObservers();
    }

    private void setupObservers() {
        accountViewModel.getUpdateResult().observe(this, message -> {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            finish();
        });

        accountViewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, "Lỗi: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void handleChangePassword() {
        String currentPassword = etCurrentPassword.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // 1. Kiểm tra đầu vào
        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ các trường.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Mật khẩu mới không khớp.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Gọi ViewModel để thực hiện thay đổi
        accountViewModel.changePassword(userEmail, currentPassword, newPassword);
    }
}
