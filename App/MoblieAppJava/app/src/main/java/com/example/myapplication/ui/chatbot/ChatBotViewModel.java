package com.example.myapplication.ui.chatbot;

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

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.util.HashMap;
import java.util.Map;

public class ChatBotViewModel extends AndroidViewModel {

    private final RequestQueue requestQueue;
    private static final String ASK_URL = "http://10.0.2.2:5000/ask";

    private final MutableLiveData<String> botResponse = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public ChatBotViewModel(@NonNull Application application) {
        super(application);

        CookieManager cookieManager = new CookieManager();
        cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL);
        java.net.CookieHandler.setDefault(cookieManager);
        
        requestQueue = Volley.newRequestQueue(application);
    }

    public LiveData<String> getBotResponse() {
        return botResponse;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void askQuestion(String question) {
        if (question == null || question.trim().isEmpty()) {
            errorMessage.setValue("Vui lòng nhập câu hỏi");
            return;
        }

        isLoading.setValue(true);
        errorMessage.setValue(null);

        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("question", question);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    ASK_URL,
                    requestBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            isLoading.setValue(false);
                            try {
                                if (response.has("answer")) {
                                    String answer = response.getString("answer");
                                    if (answer != null && !answer.trim().isEmpty()) {
                                        botResponse.setValue(answer);
                                    } else {
                                        errorMessage.setValue("Không nhận được câu trả lời từ server");
                                    }
                                } else {

                                    errorMessage.setValue("Phản hồi từ server không đúng định dạng");
                                }
                            } catch (JSONException e) {
                                errorMessage.setValue("Lỗi khi xử lý phản hồi từ server: " + e.getMessage());
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            isLoading.setValue(false);
                            String errorMsg = "Không thể kết nối đến server. Vui lòng thử lại sau.";
                            
                            if (error.networkResponse != null) {
                                int statusCode = error.networkResponse.statusCode;
                                String responseBody = null;
                                try {
                                    responseBody = new String(error.networkResponse.data, "UTF-8");
                                } catch (Exception e) {
                                    // Ignore
                                }
                                
                                if (statusCode == 408 || statusCode == 504) {
                                    errorMsg = "Yêu cầu mất quá nhiều thời gian. Vui lòng thử lại với câu hỏi ngắn gọn hơn.";
                                } else if (statusCode >= 500) {
                                    errorMsg = "Lỗi server. Vui lòng thử lại sau.";
                                } else if (statusCode >= 400) {
                                    errorMsg = "Lỗi yêu cầu. Vui lòng thử lại.";
                                } else {
                                    errorMsg = "Lỗi: " + statusCode;
                                }
                            } else if (error.getMessage() != null) {
                                String msg = error.getMessage();
                                if (msg.contains("timeout") || msg.contains("Timeout")) {
                                    errorMsg = "Yêu cầu mất quá nhiều thời gian. Vui lòng thử lại.";
                                } else {
                                    errorMsg = "Lỗi kết nối: " + msg;
                                }
                            }
                            
                            errorMessage.setValue(errorMsg);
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
                    120000,
                    0,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            ));

            requestQueue.add(request);
        } catch (JSONException e) {
            isLoading.setValue(false);
            errorMessage.setValue("Lỗi khi tạo yêu cầu");
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (requestQueue != null) {
            requestQueue.stop();
        }
    }
}
