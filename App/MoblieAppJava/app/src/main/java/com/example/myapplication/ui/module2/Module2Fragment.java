package com.example.myapplication.ui.module2;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.Module2DataAdapter;
import com.example.myapplication.model.Module2Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Module2Fragment extends Fragment {

    private List<String> danhSachMon, danhSachMien, danhSachTp, danhSachNganh;
    private ArrayAdapter<String> adapterNganh;

    private ArrayAdapter<Module2ViewModel.UniversityWithMajors> adapterDh;
    private List<Module2ViewModel.UniversityWithMajors> danhSachDh;
    private String monDuocChon1 = "",monDuocChon2="",monDuocChon3="", mienDuocChon = "", tpDuocChon = "", nganhDuocChon = "", dhDuocChon = "";
    private EditText editTexttoan, editTextvan, editTextmon3, editTextmon4, editTextmon5, editTextdiemcong, editTexthsa, editTexttsa;
    private Spinner spinnerMon1, spinnerMon2, spinnerMon3, spinnerMien, spinnerTp, spinnerNganh, spinnerDh;
    private Button btnDetails;
    private Module2DataAdapter truongAdapter;
    private RecyclerView recyclerView;
    private Module2ViewModel viewModel;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_module2, container, false);

        viewModel = new ViewModelProvider(this).get(Module2ViewModel.class);
        spinnerMon1 = view.findViewById(R.id.spinnerMon1);
        spinnerMon2 = view.findViewById(R.id.spinnerMon2);
        spinnerMon3 = view.findViewById(R.id.spinnerMon3);
        spinnerMien = view.findViewById(R.id.region);
        spinnerTp = view.findViewById(R.id.city);
        spinnerNganh = view.findViewById(R.id.expected_major);
        spinnerDh = view.findViewById(R.id.expected_univertity);
        editTextdiemcong = view.findViewById(R.id.plus);
        editTexttoan = view.findViewById(R.id.toan);
        editTextvan = view.findViewById(R.id.van);
        editTextmon3=view.findViewById(R.id.mon3);
        editTextmon4=view.findViewById(R.id.mon4);
        editTextmon5=view.findViewById(R.id.mon5);
        //editTextdiemcong=view.findViewById(R.id.plus);
        editTexthsa=view.findViewById(R.id.hsa);
        editTexttsa=view.findViewById(R.id.tsa);
        btnDetails = view.findViewById(R.id.btnDetail);
        recyclerView = view.findViewById(R.id.recyclerViewModule2Data);
        danhSachMon = Arrays.asList("Chọn","Tiếng Anh", "Vật lí", "Hóa học", "Sinh học", "Lịch sử", "Địa lí", "Tin học");
        danhSachMien = Arrays.asList("Chọn Miền", "Miền Bắc", "Miền Trung", "Miền Nam");
        danhSachTp = Arrays.asList("Chọn TP", "Hà Nội", "Đà Nẵng", "TP. Hồ Chí Minh", "Khác");
        danhSachNganh = new ArrayList<>();
        danhSachNganh.add("Đang tải...");
        danhSachNganh = new ArrayList<>();
        danhSachNganh.add("Vui lòng chọn trường");
        danhSachDh = new ArrayList<>();
        danhSachDh.add(new Module2ViewModel.UniversityWithMajors("Đang tải trường...", null, new ArrayList<>()));

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                danhSachMon
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        ArrayAdapter<String> adapterMien = new ArrayAdapter<>(requireContext(),
                R.layout.spinner_item_multiline,
                danhSachMien);
        adapterMien.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        ArrayAdapter<String> adapterTp = new ArrayAdapter<>(requireContext(),
                R.layout.spinner_item_multiline,
                danhSachTp);
        adapterTp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        adapterNganh = new ArrayAdapter<>(requireContext(),
                R.layout.spinner_item_multiline,
                danhSachNganh);
        adapterNganh.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNganh.setAdapter(adapterNganh);

        adapterDh = new ArrayAdapter<>(requireContext(),
                R.layout.spinner_item_multiline,
                danhSachDh);
        adapterDh.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        truongAdapter = new Module2DataAdapter(new ArrayList<>());
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(truongAdapter);
        recyclerView.setNestedScrollingEnabled(false);


        spinnerMon1.setAdapter(adapter);
        spinnerMon2.setAdapter(adapter);
        spinnerMon3.setAdapter(adapter);
        spinnerMien.setAdapter(adapterMien);
        spinnerTp.setAdapter(adapterTp);
        spinnerNganh.setAdapter(adapterNganh);
        spinnerDh.setAdapter(adapterDh);

        spinnerMon1.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View itemView, int position, long id) {
                monDuocChon1 = danhSachMon.get(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                monDuocChon1 = "";
            }
        });

        spinnerMon2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View itemView, int position, long id) {
                monDuocChon2 = danhSachMon.get(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                monDuocChon2 = "";
            }
        });

        spinnerMon3.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View itemView, int position, long id) {
                monDuocChon3 = danhSachMon.get(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                monDuocChon3 = "";
            }
        });

        spinnerMien.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View itemView, int position, long id) {
                mienDuocChon = danhSachMien.get(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                mienDuocChon = "";
            }
        });

        spinnerTp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View itemView, int position, long id) {
                tpDuocChon = danhSachTp.get(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                tpDuocChon = "";
            }
        });

        spinnerNganh.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View itemView, int position, long id) {
                if(danhSachNganh != null && !danhSachNganh.isEmpty() && position < danhSachNganh.size()){
                    nganhDuocChon = danhSachNganh.get(position);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                nganhDuocChon = "";
            }
        });

        viewModel.fetchMajors();

        viewModel.getMajorsLiveData().observe(getViewLifecycleOwner(), listNganh -> {
            danhSachNganh.clear();
            if (listNganh != null && !listNganh.isEmpty()) {
                danhSachNganh.addAll(listNganh);
            } else {
                danhSachNganh.add("Không tải được ngành");
            }
            adapterNganh.notifyDataSetChanged();
        });


        spinnerDh.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View itemView, int position, long id) {
                if(danhSachDh == null || danhSachDh.isEmpty() || position < 0) return;
                Module2ViewModel.UniversityWithMajors selectedUniversity = danhSachDh.get(position);
                dhDuocChon = selectedUniversity.getUniversityName();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                dhDuocChon = "";
            }
        });

        viewModel.fetchUniversities();
        viewModel.getUniversitiesLiveData().observe(getViewLifecycleOwner(), universityList -> {
            if (universityList != null && !universityList.isEmpty()) {
                danhSachDh.clear();
                danhSachDh.add(new Module2ViewModel.UniversityWithMajors("Chọn Trường", null, new ArrayList<>()));
                danhSachDh.addAll(universityList);
                adapterDh.notifyDataSetChanged();
            }
        });

        btnDetails.setOnClickListener(v ->{
            String toan = editTexttoan.getText().toString().trim();
            String van = editTextvan.getText().toString().trim();
            String mon3 = editTextmon3.getText().toString().trim();
            String mon4 = editTextmon4.getText().toString().trim();
            String mon5 = editTextmon5.getText().toString().trim();
            String diemcong = editTextdiemcong.getText().toString().trim();
            String hsa = editTexthsa.getText().toString().trim();
            String tsa = editTexttsa.getText().toString().trim();
            String tenmon3 = monDuocChon1;
            String tenmon4 = monDuocChon2;
            String tenmon5 = monDuocChon3;
            String mien = mienDuocChon;
            String tp = tpDuocChon;
            String nganh = nganhDuocChon;
            String dh = dhDuocChon;

            viewModel.sendDatatoServer(toan,van,mon3,mon4,mon5,tenmon3,tenmon4,tenmon5,diemcong,hsa,tsa,mien,tp,nganh,dh);

        });
        viewModel.getModule2DataListLiveData().observe(getViewLifecycleOwner(),this::showTruongList);
        return view;

    }
    private void showTruongList(List<Module2Data> list) {
        if (list != null) {
            truongAdapter.updateData(list);
            Toast.makeText(requireContext(), "Loaded successfully universities", Toast.LENGTH_SHORT).show();
        } else {
            truongAdapter.updateData(new ArrayList<>());
            Toast.makeText(requireContext(), "No data received from server", Toast.LENGTH_LONG).show();
        }
    }
}
