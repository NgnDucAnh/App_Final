package com.example.myapplication.ui.profile;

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

public class ProfileViewModel extends AndroidViewModel {

    private final RequestQueue requestQueue;
    private static final String PROFILE_URL = "http://10.0.2.2:3000/users/profile";

    private final MutableLiveData<JSONObject> userProfile = new MutableLiveData<>();
    private final MutableLiveData<String> updateResult = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        requestQueue = Volley.newRequestQueue(application);
    }

    public LiveData<JSONObject> getUserProfile() {
        return userProfile;
    }

    public LiveData<String> getUpdateResult() {
        return updateResult;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void loadUserProfile(String email) {
        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("email", email);
        } catch (JSONException e) {
            error.setValue("Lỗi tạo request body: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, PROFILE_URL, requestBody,
                response -> userProfile.setValue(response),
                error -> {
                    String errorMessage = "Lỗi khi tải thông tin";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String responseBody = new String(error.networkResponse.data, "utf-8");
                            JSONObject data = new JSONObject(responseBody);
                            errorMessage = data.optString("message", "Lỗi server");
                        } catch (Exception e) {
                            // Bỏ qua
                        }
                    }
                    this.error.setValue(errorMessage);
                }
        );
        requestQueue.add(request);
    }


    public void saveUserProfile(String email, String username, String dob, String phone, String address) {
        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("email", email);
            requestBody.put("username", username);
            requestBody.put("dateOfBirth", dob);
            requestBody.put("phoneNumber", phone);
            requestBody.put("address", address);
        } catch (JSONException e) {
            error.setValue("Lỗi tạo request body: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, PROFILE_URL, requestBody,
                response -> {
                    try {
                        updateResult.setValue(response.getString("message"));
                    } catch (JSONException e) {
                        updateResult.setValue("Cập nhật thành công!");
                    }
                },
                error -> {
                    String errorMessage = "Lỗi khi cập nhật";
                     if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String responseBody = new String(error.networkResponse.data, "utf-8");
                            JSONObject data = new JSONObject(responseBody);
                            errorMessage = data.optString("message", "Lỗi server");
                        } catch (Exception e) {
                            // Bỏ qua
                        }
                    }
                    this.error.setValue(errorMessage);
                }
        );
        requestQueue.add(request);
    }
}
