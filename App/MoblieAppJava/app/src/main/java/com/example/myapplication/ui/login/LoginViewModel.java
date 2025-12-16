package com.example.myapplication.ui.login;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginViewModel extends AndroidViewModel {
    private final MutableLiveData<String> loginResult = new MutableLiveData<>();
    private final RequestQueue requestQueue;

    public LoginViewModel(@NonNull Application application) {
        super(application);
        requestQueue = Volley.newRequestQueue(application);
    }

    public LiveData<String> getLoginResult() {
        return loginResult;
    }

    public void login(String email, String password) {
        String url = "http://10.0.2.2:3000/users/login";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", email);
            jsonBody.put("password", password);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        sendRequest(url, jsonBody, "Yêu cầu xác thực OTP");
    }


    public void loginWithGoogle(String email, String uid, String displayName, String photoUrl) {
        String url = "http://10.0.2.2:3000/users/google-login";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", email);
            jsonBody.put("uid", uid);
            jsonBody.put("username", displayName);
            jsonBody.put("photoUrl", photoUrl);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }
        sendRequest(url, jsonBody, "Google Login thành công");
    }

    public void loginWithFacebook(String email, String uid, String displayName, String photoUrl) {
        String url = "http://10.0.2.2:3000/users/facebook-login";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", email);
            jsonBody.put("uid", uid);
            jsonBody.put("username", displayName);
            jsonBody.put("photoUrl", photoUrl);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }
        sendRequest(url, jsonBody, "Facebook Login thành công");
    }

    private void sendRequest(String url, JSONObject jsonBody, String expectedMessage) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String message = response.optString("message", "Có lỗi xảy ra");

                            if (message.equals(expectedMessage) || message.contains("thành công")) {
                                loginResult.setValue(expectedMessage);
                            } else {
                                loginResult.setValue(message);
                            }
                        } catch (Exception e) {
                            loginResult.setValue("Lỗi xử lý dữ liệu: " + e.getMessage());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        String errorMessage = "Lỗi kết nối server";

                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            try {
                                String errorData = new String(error.networkResponse.data, "UTF-8");
                                JSONObject errorJson = new JSONObject(errorData);
                                errorMessage = errorJson.optString("message", errorMessage);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else if (error.getMessage() != null) {
                            errorMessage = error.getMessage();
                        }

                        loginResult.setValue(errorMessage);
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json; charset=UTF-8");
                return headers;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                30000,
                0,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        requestQueue.add(request);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (requestQueue != null) {
            requestQueue.stop();
        }
    }
}