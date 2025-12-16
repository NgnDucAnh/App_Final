package com.example.myapplication.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;

public class OtpVerificationActivity extends AppCompatActivity {

    private EditText otpEditText;
    private Button verifyButton;
    private OtpViewModel viewModel;
    private String userEmail;

    private Button switchToSmsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);

        userEmail = getIntent().getStringExtra("USER_EMAIL");
        if (userEmail == null || userEmail.isEmpty()) {
            Toast.makeText(this, "Lỗi: Không tìm thấy email", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        otpEditText = findViewById(R.id.input_otp);
        verifyButton = findViewById(R.id.btn_verify_otp);
        viewModel = new ViewModelProvider(this).get(OtpViewModel.class);

        viewModel.getVerificationResult().observe(this, result -> {
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();

            if (result.startsWith("Xác thực thành công")) {
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        verifyButton.setOnClickListener(v -> {
            String otp = otpEditText.getText().toString().trim();
            if (otp.length() < 6) {
                Toast.makeText(this, "Vui lòng nhập đủ 6 số OTP", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.verifyOtp(userEmail, otp);
        });

        switchToSmsButton = findViewById(R.id.btn_switch_to_sms);
        switchToSmsButton.setOnClickListener(v -> {
            Intent intent = new Intent(OtpVerificationActivity.this, SmsVerificationActivity.class);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });
    }
}