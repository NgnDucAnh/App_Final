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

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class SignUpViewModel extends AndroidViewModel {
    private final MutableLiveData<String> signUpResult = new MutableLiveData<>();
    private final RequestQueue requestQueue;

    public SignUpViewModel(@NonNull Application application) {
        super(application);
        requestQueue = Volley.newRequestQueue(application);
    }

    public LiveData<String> getSignUpResult() {
        return signUpResult;
    }


    public void signUp(String email, String password, String username) {
        String url = "http://10.0.2.2:3000/users/signup";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", email);
            jsonBody.put("password", password);
            jsonBody.put("username", username);
        } catch (JSONException e) {
            signUpResult.postValue("Lỗi tạo JSON: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonBody,
                response -> {
                    try {
                        String message = response.getString("message");
                        signUpResult.postValue(message);
                    } catch (JSONException e) {
                        signUpResult.postValue("Lỗi xử lý phản hồi: " + e.getMessage());
                    }
                },
                error -> {
                    String message = "Lỗi không xác định";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String responseBody = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                            JSONObject data = new JSONObject(responseBody);
                            message = data.optString("message", "Lỗi từ server");
                        } catch (Exception e) {
                            message = "Lỗi phân tích phản hồi lỗi";
                        }
                    } else if (error.getMessage() != null) {
                        message = error.getMessage();
                    }
                    signUpResult.postValue(message);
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
