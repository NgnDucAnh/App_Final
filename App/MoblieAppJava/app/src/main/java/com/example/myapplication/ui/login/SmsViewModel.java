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

public class SmsViewModel extends AndroidViewModel {
    private final RequestQueue requestQueue;

    private final MutableLiveData<String> sendSmsResult = new MutableLiveData<>();
    private final MutableLiveData<String> verifySmsResult = new MutableLiveData<>();

    public SmsViewModel(@NonNull Application application) {
        super(application);
        requestQueue = Volley.newRequestQueue(application);
    }

    public LiveData<String> getSendSmsResult() {
        return sendSmsResult;
    }

    public LiveData<String> getVerifySmsResult() {
        return verifySmsResult;
    }

    public void sendSmsOtp(String email, String fullPhoneNumber) {
        String url = "http://10.0.2.2:3000/users/send-sms-otp";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", email);
            jsonBody.put("phoneNumber", fullPhoneNumber);
        } catch (JSONException e) {
            sendSmsResult.setValue("Lỗi tạo request: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                response -> {
                    try {
                        sendSmsResult.setValue(response.getString("message"));
                    } catch (Exception e) {
                        sendSmsResult.setValue(e.getMessage());
                    }
                },
                error -> {
                    sendSmsResult.setValue(parseVolleyError(error));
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

    public void verifySmsOtp(String email, String otp) {
        String url = "http://10.0.2.2:3000/users/verify-sms-otp";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", email);
            jsonBody.put("otp", otp);
        } catch (JSONException e) {
            verifySmsResult.setValue("Lỗi tạo request: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                response -> {
                    try {
                        verifySmsResult.setValue(response.getString("message"));
                    } catch (Exception e) {
                        verifySmsResult.setValue(e.getMessage());
                    }
                },
                error -> {
                    verifySmsResult.setValue(parseVolleyError(error));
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

    private String parseVolleyError(com.android.volley.VolleyError error) {
        if (error.networkResponse != null && error.networkResponse.data != null) {
            try {
                String body = new String(error.networkResponse.data, "UTF-8");
                JSONObject errorJson = new JSONObject(body);
                return errorJson.getString("message");
            } catch (Exception e) {
                return "Lỗi không xác định";
            }
        }
        return "Lỗi kết nối: " + error.getMessage();
    }
}