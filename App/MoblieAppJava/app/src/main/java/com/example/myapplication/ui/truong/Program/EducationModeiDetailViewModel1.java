package com.example.myapplication.ui.truong.Program;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.myapplication.model.Section;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EducationModeiDetailViewModel1 extends AndroidViewModel {

    private final RequestQueue requestQueue;
    public final MutableLiveData<List<Section>> sectionsLiveData = new MutableLiveData<>();


    public LiveData<List<Section>> getSectionsLiveData() {
        return sectionsLiveData;
    }
    public EducationModeiDetailViewModel1(@NonNull Application application) {
        super(application);
        requestQueue = Volley.newRequestQueue(application);
    }

    public void loadData(String truongcode, String data) {
        String url = "http://10.0.2.2:3000/universities/"+truongcode+"/news/"+data;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray noidung = response.getJSONArray("sections");
                        List<Section> dataList = new ArrayList<>();
                        for (int i = 0; i < noidung.length(); i++) {
                            JSONObject obj = noidung.getJSONObject(i);
                            String title = obj.optString("title");
                            Log.d("Loadding",title );
                            JSONArray contentArray = obj.getJSONArray("content");
                            List<String> contentList = new ArrayList<>();
                            for (int j = 0; j < contentArray.length(); j++) {
                                contentList.add(contentArray.getString(j));
                            }
                            dataList.add(new Section(title, contentList));
                        }
                        sectionsLiveData.setValue(dataList);
                        Log.d("Loadding",dataList +"Loi");
                    } catch (JSONException e) {
                        Log.e("JSON_PARSE_ERROR", e.toString());

                        e.printStackTrace();
                    }
                },
                error -> {
                    error.printStackTrace();
                });
        requestQueue.add(request);
    }



}
