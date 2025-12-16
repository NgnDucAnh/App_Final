package com.example.myapplication.ui.login;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class OtpViewModel extends AndroidViewModel {
    private final MutableLiveData<String> verificationResult = new MutableLiveData<>();
    private final RequestQueue requestQueue;

    public OtpViewModel(@NonNull Application application) {
        super(application);
        requestQueue = Volley.newRequestQueue(application);
    }

    public LiveData<String> getVerificationResult() {
        return verificationResult;
    }

    public void verifyOtp(String email, String otp) {
        String url = "http://10.0.2.2:3000/users/verify-otp";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", email);
            jsonBody.put("otp", otp);
        } catch (JSONException e) {
            verificationResult.setValue("Lỗi tạo request");
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonBody,
                response -> {
                    try {
                        String message = response.getString("message");
                        verificationResult.setValue(message);
                    } catch (Exception e) {
                        verificationResult.setValue(e.getMessage());
                    }
                },
                error -> {
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String body = new String(error.networkResponse.data);
                            JSONObject errorJson = new JSONObject(body);
                            verificationResult.setValue(errorJson.getString("message"));
                        } catch (Exception e) {
                            verificationResult.setValue("Mã OTP không hợp lệ");
                        }
                    } else {
                        verificationResult.setValue(error.getMessage());
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json; charset=UTF-8");
                return headers;
            }
        };
        requestQueue.add(request);
    }
}