package com.example.myapplication.ui.favourite;

import android.app.Application;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FavouriteViewModel extends AndroidViewModel {

    private static final String TAG = "FavouriteViewModel";
    private static final String BASE_URL = "http://10.0.2.2:3000/users/favourites";

    private final MutableLiveData<List<FavouriteItem>> favouriteItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    private final RequestQueue requestQueue;

    public FavouriteViewModel(@NonNull Application application) {
        super(application);
        requestQueue = Volley.newRequestQueue(application);
    }

    public LiveData<List<FavouriteItem>> getFavouriteItems() {
        return favouriteItems;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void loadFavouriteItems(String email) {
        if (email == null || email.isEmpty()) {
            favouriteItems.setValue(Collections.emptyList());
            return;
        }

        isLoading.setValue(true);
        String url = BASE_URL + "?email=" + Uri.encode(email);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    favouriteItems.setValue(parseResponse(response));
                    isLoading.setValue(false);
                },
                volleyError -> {
                    Log.e(TAG, "loadFavouriteItems: error", volleyError);
                    isLoading.setValue(false);
                    error.setValue("Không thể tải danh sách yêu thích.");
                });
        request.setTag(TAG);
        requestQueue.add(request);
    }

    private List<FavouriteItem> parseResponse(JSONObject response) {
        List<FavouriteItem> result = new ArrayList<>();
        if (response == null) {
            return result;
        }
        JSONArray favouritesArray = response.optJSONArray("favourites");
        if (favouritesArray == null) {
            return result;
        }

        for (int i = 0; i < favouritesArray.length(); i++) {
            JSONObject item = favouritesArray.optJSONObject(i);
            if (item == null) continue;
            String id = item.optString("schoolId");
            String name = item.optString("schoolName");
            String location = item.optString("location");
            String imageUrl = item.optString("imageUrl");
            result.add(new FavouriteItem(id, name, location, imageUrl));
        }
        return result;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        requestQueue.cancelAll(TAG);
        requestQueue.stop();
    }
}
