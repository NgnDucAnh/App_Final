package com.example.myapplication.ui.profile;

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

import com.example.myapplication.databinding.FragmentProfileBinding;
import com.example.myapplication.ui.login.LoginActivity;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel profileViewModel;
    private String userEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getContext());
        userEmail = prefs.getString("user_email", null);

        if (userEmail == null) {
            Toast.makeText(getContext(), "Lỗi: Không tìm thấy thông tin đăng nhập.", Toast.LENGTH_LONG).show();
            return;
        }

        setupObservers();
        setupClickListeners();

        profileViewModel.loadUserProfile(userEmail);
    }

    private void setupObservers() {
        profileViewModel.getUserProfile().observe(getViewLifecycleOwner(), userProfile -> {
            if (userProfile != null) {
                binding.textName.setText(userProfile.optString("username", "N/A"));
                binding.textEmail.setText(userProfile.optString("email", "N/A"));
            }
        });

        profileViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), "Lỗi: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupClickListeners() {
        binding.thongtincanhan.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ThongTinCaNhanActivity.class);
            startActivity(intent);
        });

        binding.thongtintaikhoan.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ThayDoiThongTinTaiKhoanActivity.class);
            startActivity(intent);
        });

        binding.btnLogout.setOnClickListener(v -> {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getContext());
            prefs.edit().remove("user_email").apply();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        binding.thongbao.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Chức năng đang phát triển.", Toast.LENGTH_SHORT).show();
        });

        binding.vantay.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Chức năng đang phát triển.", Toast.LENGTH_SHORT).show();
        });

        
        binding.topBar.btnBack.setOnClickListener(v -> {
            requireActivity().getOnBackPressedDispatcher().onBackPressed();
        });
    }

    @Override
    public void onResume() {
        super.onResume();

        if (userEmail != null) {
            profileViewModel.loadUserProfile(userEmail);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
