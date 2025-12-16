package com.example.myapplication.ui.login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
// --- IMPORT FACEBOOK ---
import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
// -----------------------
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FacebookAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import java.util.Arrays;

public class LoginActivity extends AppCompatActivity {
    private EditText emailEditText, passwordEditText;
    private Button loginButton, signUpButton;
    private ImageButton googleButton, facebookButton;

    private LoginViewModel viewModel;
    private String userEmail;

    private GoogleSignInClient mGoogleSignInClient;
    private FirebaseAuth mAuth;
    private ActivityResultLauncher<Intent> googleSignInLauncher;
    private static final String TAG = "SocialLogin";

    private CallbackManager callbackManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        configureGoogleSignIn();

        configureFacebookSignIn();

        initViewsAndLogic();

        setupButtonListeners();
    }

    private void configureFacebookSignIn() {
        callbackManager = CallbackManager.Factory.create();

        LoginManager.getInstance().registerCallback(callbackManager,
                new FacebookCallback<LoginResult>() {
                    @Override
                    public void onSuccess(LoginResult loginResult) {
                        Log.d(TAG, "Facebook: Đăng nhập thành công.");
                        handleFacebookAccessToken(loginResult.getAccessToken());
                    }

                    @Override
                    public void onCancel() {
                        Log.d(TAG, "Facebook: Người dùng hủy đăng nhập.");
                    }

                    @Override
                    public void onError(FacebookException exception) {
                        Log.w(TAG, "Facebook: Lỗi đăng nhập.", exception);
                        Toast.makeText(LoginActivity.this, "Lỗi kết nối Facebook.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void handleFacebookAccessToken(AccessToken token) {
        Toast.makeText(this, "Đang xác thực Facebook...", Toast.LENGTH_SHORT).show();

        AuthCredential credential = FacebookAuthProvider.getCredential(token.getToken());
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        Log.d(TAG, "Firebase Auth (Facebook) thành công.");
                        updateUI(user, "facebook");
                    } else {
                        Log.w(TAG, "Firebase Auth (Facebook) thất bại.", task.getException());
                        Toast.makeText(this, "Xác thực thất bại.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void configureGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                        try {
                            GoogleSignInAccount account = task.getResult(ApiException.class);
                            firebaseAuthWithGoogle(account.getIdToken());
                        } catch (ApiException e) {
                            Log.w(TAG, "Google sign in failed", e);
                        }
                    }
                });
    }

    private void signInWithGoogle() {
        mGoogleSignInClient.signOut();
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        googleSignInLauncher.launch(signInIntent);
    }

    private void firebaseAuthWithGoogle(String idToken) {
        Toast.makeText(this, "Đang xác thực Google...", Toast.LENGTH_SHORT).show();
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        updateUI(user, "google");
                    } else {
                        Toast.makeText(this, "Xác thực thất bại.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateUI(FirebaseUser user, String provider) {
        if (user != null) {
            Toast.makeText(this, "Đang đồng bộ dữ liệu...", Toast.LENGTH_SHORT).show();

            String email = user.getEmail();
            String uid = user.getUid();
            String name = user.getDisplayName();
            String photoUrl = (user.getPhotoUrl() != null) ? user.getPhotoUrl().toString() : "";

            if ("google".equals(provider)) {
                viewModel.loginWithGoogle(email, uid, name, photoUrl);
            } else if ("facebook".equals(provider)) {
                viewModel.loginWithFacebook(email, uid, name, photoUrl);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        callbackManager.onActivityResult(requestCode, resultCode, data);
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void setupButtonListeners() {
        googleButton = findViewById(R.id.btn_google_icon);
        googleButton.setOnClickListener(v -> signInWithGoogle());

        facebookButton = findViewById(R.id.btn_facebook_icon);
        facebookButton.setOnClickListener(v -> {
            LoginManager.getInstance().logInWithReadPermissions(LoginActivity.this, Arrays.asList("email", "public_profile"));
        });
    }

    private void initViewsAndLogic() {
        emailEditText = findViewById(R.id.input_name);
        passwordEditText = findViewById(R.id.input_password);
        loginButton = findViewById(R.id.btnDangnhap);
        signUpButton = findViewById(R.id.btn_sign_up);
        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);


        viewModel.getLoginResult().observe(this, result -> {
            loginButton.setEnabled(true);
            loginButton.setText("Đăng nhập");

            if (result == null) return;
            Toast.makeText(LoginActivity.this, result, Toast.LENGTH_SHORT).show();

            if (result.startsWith("Yêu cầu xác thực OTP")) {
                Intent intent = new Intent(LoginActivity.this, OtpVerificationActivity.class);
                intent.putExtra("USER_EMAIL", userEmail);
                startActivity(intent);
                finish();
            }
            else if (result.equals("Google Login thành công") || result.equals("Facebook Login thành công")) {
                SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
                FirebaseUser user = mAuth.getCurrentUser();
                if (user != null) {
                    prefs.edit().putString("user_email", user.getEmail()).apply();
                }
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        loginButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }
            loginButton.setEnabled(false);
            loginButton.setText("Đang xử lý...");
            this.userEmail = email;
            viewModel.login(email, password);
        });

        signUpButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });
    }
}