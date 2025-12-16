package com.example.myapplication.ui.module2;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.myapplication.model.Module2Data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Module2ViewModel extends AndroidViewModel {
    public static class UniversityWithMajors {
        private String universityName;
        private String universityId;
        private List<String> majors;

        public UniversityWithMajors(String universityName, String universityId, List<String> majors) {
            this.universityName = universityName;
            this.universityId = universityId;
            this.majors = majors;
        }

        public String getUniversityName() { return universityName; }
        public String getUniversityId() { return universityId; }
        public List<String> getMajors() { return majors; }

        @NonNull
        @Override
        public String toString() { return this.universityName; }
    }

    private final MutableLiveData<List<Module2Data>> module2DataListLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<String>> majorsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<UniversityWithMajors>> universitiesLiveData = new MutableLiveData<>();
    private final RequestQueue requestQueue;

    public Module2ViewModel(@NonNull Application application) {
        super(application);
        requestQueue = Volley.newRequestQueue(application);
    }

    public LiveData<List<Module2Data>> getModule2DataListLiveData() { return module2DataListLiveData; }
    public LiveData<List<String>> getMajorsLiveData() { return majorsLiveData; }
    public LiveData<List<UniversityWithMajors>> getUniversitiesLiveData() { return universitiesLiveData; }

    public void fetchUniversities() {
        String url = "http://10.0.2.2:3000/majors";
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        List<UniversityWithMajors> universityList = new ArrayList<>();
                        universityList.add(new UniversityWithMajors("Chọn Trường", null, new ArrayList<>()));
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject uniObject = response.getJSONObject(i);
                            String uniName = uniObject.getString("universityName");
                            String uniId = uniObject.optString("universityId", null);
                            JSONArray majorsArray = uniObject.getJSONArray("majors");
                            List<String> majorsList = new ArrayList<>();
                            for (int j = 0; j < majorsArray.length(); j++) {
                                majorsList.add(majorsArray.getString(j));
                            }
                            universityList.add(new UniversityWithMajors(uniName, uniId, majorsList));
                        }
                        universitiesLiveData.postValue(universityList);
                    } catch (JSONException e) {
                        Log.e("Module2ViewModel", "Lỗi parse JSON trường: " + e.getMessage());
                        universitiesLiveData.postValue(null);
                    }
                },
                error -> {
                    Log.e("Module2ViewModel", "Lỗi Volley khi lấy trường: " + error.toString());
                    universitiesLiveData.postValue(null);
                }
        );
        requestQueue.add(jsonArrayRequest);
    }

    public void fetchMajors() {
        String url = "http://10.0.2.2:3000/majors/majors-list";

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        List<String> majorsList = new ArrayList<>();
                        majorsList.add("Chọn Ngành");

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject majorObject = response.getJSONObject(i);

                            if (majorObject.has("name")) {
                                String majorName = majorObject.getString("name");
                                majorsList.add(majorName);
                            }
                        }
                        majorsLiveData.postValue(majorsList);
                    } catch (JSONException e) {
                        Log.e("Module2ViewModel", "Lỗi parse JSON ngành: " + e.getMessage());
                        majorsLiveData.postValue(new ArrayList<>());
                    }
                },
                error -> {
                    Log.e("Module2ViewModel", "Lỗi Volley khi lấy ngành: " + error.toString());
                    majorsLiveData.postValue(null);
                }
        );
        requestQueue.add(jsonArrayRequest);
    }

    public void sendDatatoServer(String toan, String van, String mon3, String mon4, String mon5,
                                 String tenmon3, String tenmon4, String tenmon5, String diemcong,
                                 String hsa, String tsa, String mien, String tp, String nganh, String dh) {
        try {
            String url = "http://10.0.2.2:5000/recommend";
            JSONObject js = new JSONObject();
            JSONObject thpt = new JSONObject();

            if (mon3 == null || mon3.trim().isEmpty()) mon3 = "0";
            if (tenmon3 == null || tenmon3.trim().isEmpty()) tenmon3 = "Tiếng Anh";

            if (mon4 == null || mon4.trim().isEmpty()) mon4 = "0";
            if (tenmon4 == null || tenmon4.trim().isEmpty()) tenmon4 = "Tiếng Anh";

            if (mon5 == null || mon5.trim().isEmpty()) mon5 = "0";
            if (tenmon5 == null || tenmon5.trim().isEmpty()) tenmon5 = "Tiếng Anh";

            if (mien == null || mien.trim().isEmpty()) mien = "Miền Bắc";
            if (tp == null || tp.trim().isEmpty()) tp = "Hà Nội";
            if (diemcong == null || diemcong.trim().isEmpty()) diemcong = "0";
            if (hsa == null || hsa.trim().isEmpty()) hsa = "10";
            if (tsa == null || tsa.trim().isEmpty()) tsa = "10";

            thpt.put("Toán", Double.parseDouble(toan));
            thpt.put("Ngữ văn", Double.parseDouble(van));
            thpt.put(tenmon3, Double.parseDouble(mon3));
            thpt.put(tenmon4, Double.parseDouble(mon4));
            thpt.put(tenmon5, Double.parseDouble(mon5));
            thpt.put("plus", Double.parseDouble(diemcong));

            js.put("THPT", thpt);
            js.put("HSA", Double.parseDouble(hsa));
            js.put("TSA", Double.parseDouble(tsa));
            js.put("Region", mien);
            js.put("City", tp);
            js.put("Expected_major", nganh);
            js.put("Expected_university", dh);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    js,
                    response -> {
                        try {
                            JSONArray resultsArray = response.getJSONArray("data");

                            List<Module2Data> dataList = parseTruong(resultsArray);
                            module2DataListLiveData.setValue(dataList);
                            Log.d("Module2ViewModel", "Parsed successfully: " + dataList.size() + " items");
                        } catch (Exception e) {
                            Log.e("Module2ViewModel", "Error parsing response: " + e.getMessage());
                            module2DataListLiveData.setValue(null);
                        }
                    },
                    error -> {
                        Log.e("Module2ViewModel", "Volley Error: " + error.toString());
                        module2DataListLiveData.setValue(null);
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json; charset=UTF-8");
                    return headers;
                }
            };
            requestQueue.add(request);
        } catch (Exception e) {
            Log.e("Module2ViewModel", "Error creating JSON request: " + e.getMessage());
        }
    }

    private List<Module2Data> parseTruong(JSONArray resultsArray) throws JSONException {
        List<Module2Data> dataList = new ArrayList<>();
        for (int i = 0; i < resultsArray.length(); i++) {
            JSONObject item = resultsArray.getJSONObject(i);
            Module2Data data = new Module2Data(
                    String.valueOf(item.optDouble("academic_fit_score", 0)),
                    String.valueOf(item.optDouble("benmark", 0)),
                    item.optString("combination", ""),
                    item.optString("major_name", ""),
                    String.valueOf(item.optDouble("final_score", 0)),
                    item.optString("method", ""),
                    String.valueOf(item.optDouble("major_simlarity_score", 0)),
                    String.valueOf(item.optDouble("suitable_rate", 0)),
                    item.optString("universityId", ""),
                    String.valueOf(item.optDouble("user_score", 0)),
                    String.valueOf(item.optDouble("university_score", 0)),
                    String.valueOf(item.optDouble("score_match", 0))
            );
            dataList.add(data);
        }
        return dataList;
    }
}