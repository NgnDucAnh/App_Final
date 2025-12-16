package com.example.myapplication.ui.profile;

import android.app.Application;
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

public class AccountViewModel extends AndroidViewModel {

    private final MutableLiveData<String> updateResult = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final RequestQueue requestQueue;
    private final String API_URL = "http://10.0.2.2:3000/users/account/password";

    public AccountViewModel(Application application) {
        super(application);
        requestQueue = Volley.newRequestQueue(application);
    }

    public LiveData<String> getUpdateResult() {
        return updateResult;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void changePassword(String email, String currentPassword, String newPassword) {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", email);
            jsonBody.put("currentPassword", currentPassword);
            jsonBody.put("newPassword", newPassword);
        } catch (JSONException e) {
            error.postValue("Lỗi tạo request: " + e.getMessage());
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.PUT, API_URL, jsonBody,
                response -> {
                    try {
                        updateResult.postValue(response.getString("message"));
                    } catch (JSONException e) {
                        error.postValue("Lỗi parse response: " + e.getMessage());
                    }
                },
                volleyError -> {
                    String errorMessage = "Lỗi không xác định";
                    if (volleyError.networkResponse != null && volleyError.networkResponse.data != null) {
                        try {
                            String responseBody = new String(volleyError.networkResponse.data, StandardCharsets.UTF_8);
                            JSONObject data = new JSONObject(responseBody);
                            errorMessage = data.getString("message");
                        } catch (JSONException e) {
                            errorMessage = "Lỗi parse error response";
                        }
                    }
                    error.postValue(errorMessage);
                }
        );

        requestQueue.add(jsonObjectRequest);
    }
}
