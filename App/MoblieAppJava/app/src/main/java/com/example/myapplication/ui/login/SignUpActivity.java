package com.example.myapplication.ui.login;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.R;

public class SignUpActivity extends AppCompatActivity {


    private EditText inputEmail, inputPassword, inputUsername;
    private Button actualSignUpButton, signInButton, buttonBack;
    private SignUpViewModel signUpViewModel;

    @Override
    public void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        signUpViewModel = new ViewModelProvider(this).get(SignUpViewModel.class);


        inputEmail = findViewById(R.id.input_email);
        inputPassword = findViewById(R.id.input_password);
        inputUsername = findViewById(R.id.input_username);
        actualSignUpButton = findViewById(R.id.button2);
        signInButton = findViewById(R.id.btn_sign_up);
        buttonBack = findViewById(R.id.buttonBack);


        signUpViewModel.getSignUpResult().observe(this, result -> {
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();
            if ("Tạo tài khoản thành công!".equals(result)) {
                finish();
            }
        });


        actualSignUpButton.setOnClickListener(v->{
            String email = inputEmail.getText().toString().trim();
            String password = inputPassword.getText().toString().trim();
            String username = inputUsername.getText().toString().trim();


            if (email.isEmpty() || password.isEmpty() || username.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }


            signUpViewModel.signUp(email, password, username);
        });

        signInButton.setOnClickListener(v -> finish());
        buttonBack.setOnClickListener(v -> finish());
    }
}
