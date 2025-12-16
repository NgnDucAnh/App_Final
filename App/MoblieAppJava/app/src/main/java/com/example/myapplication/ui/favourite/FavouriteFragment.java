package com.example.myapplication.ui.favourite;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.myapplication.databinding.FragmentFavouriteBinding;
import com.example.myapplication.ui.truong.TruongDetailActivity;


public class FavouriteFragment extends Fragment {

    private FragmentFavouriteBinding binding;
    private FavouriteAdapter adapter;
    private FavouriteViewModel favouriteViewModel;
    private String userEmail;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFavouriteBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        favouriteViewModel = new ViewModelProvider(this).get(FavouriteViewModel.class);

        setupRecyclerView();
        setupToolbar();
        observeViewModel();
        resolveUserEmail();
    }

    private void setupRecyclerView() {
        adapter = new FavouriteAdapter();
        binding.rvFavourite.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvFavourite.setAdapter(adapter);
        adapter.setOnFavouriteClickListener(item -> {
            Intent intent = new Intent(requireContext(), TruongDetailActivity.class);
            intent.putExtra("truong_code", item.getId());
            startActivity(intent);
        });
    }

    private void setupToolbar() {
        binding.btnBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
    }

    private void observeViewModel() {
        favouriteViewModel.getFavouriteItems().observe(getViewLifecycleOwner(), adapter::setItems);
        favouriteViewModel.getError().observe(getViewLifecycleOwner(), message -> {
            if (message != null && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resolveUserEmail() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        userEmail = prefs.getString("user_email", null);
        if (userEmail == null) {
            Toast.makeText(requireContext(), "Vui lòng đăng nhập để xem danh sách yêu thích.", Toast.LENGTH_SHORT).show();
        } else {
            favouriteViewModel.loadFavouriteItems(userEmail);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (userEmail != null) {
            favouriteViewModel.loadFavouriteItems(userEmail);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
