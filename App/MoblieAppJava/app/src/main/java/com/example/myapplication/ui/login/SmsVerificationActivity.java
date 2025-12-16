package com.example.myapplication.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

public class SmsVerificationActivity extends AppCompatActivity {
    private EditText phoneEditText, otpEditText;
    private Button sendOtpButton, verifyOtpButton, backToEmailButton;
    private LinearLayout sendPhoneLayout, verifyOtpLayout;
    private TextView resendCodeTextView;
    private FirebaseAuth mAuth;
    private String mVerificationId;
    private PhoneAuthProvider.ForceResendingToken mResendToken;
    private PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallbacks;

    private String mFullPhoneNumber;
    private static final String TAG = "PhoneAuth";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms_verification);

        mAuth = FirebaseAuth.getInstance();

        initViews();

        initPhoneAuthCallbacks();

        sendOtpButton.setOnClickListener(v -> sendVerificationCode());
        verifyOtpButton.setOnClickListener(v -> verifyCode());
        backToEmailButton.setOnClickListener(v -> {
            finish();
        });

        resendCodeTextView.setOnClickListener(v -> {
            if (mResendToken != null) {
                resendVerificationCode(mFullPhoneNumber, mResendToken);
            } else {
                Toast.makeText(this, "Không thể gửi lại mã lúc này.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initViews() {
        phoneEditText = findViewById(R.id.input_phone_number);
        otpEditText = findViewById(R.id.input_sms_otp);
        sendOtpButton = findViewById(R.id.btn_send_sms_otp);
        verifyOtpButton = findViewById(R.id.btn_verify_sms_otp);
        sendPhoneLayout = findViewById(R.id.layout_send_phone);
        verifyOtpLayout = findViewById(R.id.layout_verify_otp);
        resendCodeTextView = findViewById(R.id.tv_resend_code);
        backToEmailButton = findViewById(R.id.btn_back_to_email);
    }

    private void initPhoneAuthCallbacks() {
        mCallbacks = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            @Override
            public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                Log.d(TAG, "onVerificationCompleted:" + credential);

                String code = credential.getSmsCode();
                if (code != null) {
                    otpEditText.setText(code);
                    signInWithPhoneAuthCredential(credential);
                }
            }

            @Override
            public void onVerificationFailed(@NonNull FirebaseException e) {
                Log.w(TAG, "onVerificationFailed", e);
                sendOtpButton.setEnabled(true);
                Toast.makeText(SmsVerificationActivity.this, "Lỗi gửi SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();

                if (e instanceof FirebaseAuthInvalidCredentialsException) {
                    phoneEditText.setError("Số điện thoại không hợp lệ.");
                }
            }

            @Override
            public void onCodeSent(@NonNull String verificationId,
                                   @NonNull PhoneAuthProvider.ForceResendingToken token) {
                Log.d(TAG, "onCodeSent:" + verificationId);

                mVerificationId = verificationId;
                mResendToken = token;

                Toast.makeText(SmsVerificationActivity.this, "Mã OTP đã được gửi!", Toast.LENGTH_SHORT).show();
                updateUiCodeSent();
            }
        };
    }

    private void sendVerificationCode() {
        String phoneNumber = phoneEditText.getText().toString().trim();

        if (phoneNumber.length() != 9) {
            phoneEditText.setError("Số điện thoại phải có 9 chữ số (bỏ số 0 ở đầu)");
            phoneEditText.requestFocus();
            return;
        }

        this.mFullPhoneNumber = "+84" + phoneNumber;

        sendOtpButton.setEnabled(false);
        Toast.makeText(this, "Đang gửi OTP...", Toast.LENGTH_SHORT).show();

        startPhoneNumberVerification(mFullPhoneNumber);
    }

    private void startPhoneNumberVerification(String phoneNumber) {
        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(mAuth)
                        .setPhoneNumber(phoneNumber)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(this)
                        .setCallbacks(mCallbacks)
                        .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void resendVerificationCode(String phoneNumber, PhoneAuthProvider.ForceResendingToken token) {
        Toast.makeText(this, "Đang gửi lại OTP...", Toast.LENGTH_SHORT).show();
        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(mAuth)
                        .setPhoneNumber(phoneNumber)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(this)
                        .setCallbacks(mCallbacks)
                        .setForceResendingToken(token)
                        .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void verifyCode() {
        String code = otpEditText.getText().toString().trim();

        if (code.length() != 6) {
            otpEditText.setError("Mã OTP phải có 6 chữ số");
            otpEditText.requestFocus();
            return;
        }

        verifyOtpButton.setEnabled(false);

        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(mVerificationId, code);

        signInWithPhoneAuthCredential(credential);
    }
    private void signInWithPhoneAuthCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(SmsVerificationActivity.this, "Xác thực thành công!", Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(SmsVerificationActivity.this, MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            verifyOtpButton.setEnabled(true);
                            Toast.makeText(SmsVerificationActivity.this, "Mã OTP không đúng hoặc có lỗi xảy ra.", Toast.LENGTH_LONG).show();
                            if (task.getException() instanceof FirebaseAuthInvalidCredentialsException) {
                                otpEditText.setError("Mã OTP không hợp lệ.");
                            }
                        }
                    }
                });
    }

    private void updateUiCodeSent() {
        sendPhoneLayout.setVisibility(View.GONE);
        verifyOtpLayout.setVisibility(View.VISIBLE);
        sendOtpButton.setEnabled(true);
    }
}