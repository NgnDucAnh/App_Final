package com.example.myapplication.ui.truong.Program;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;


import com.example.myapplication.R;
import com.example.myapplication.helper.TableMohinhHelper;
import com.example.myapplication.model.Mohinh;
import com.example.myapplication.model.Section;


import java.util.ArrayList;
import java.util.List;

public class EducationModeDetailActivity extends AppCompatActivity {

    private LinearLayout noidung;
    private EducationModeiDetailViewModel1 viewModel;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mohinhdaotaochitiet);
        btnBack = findViewById(R.id.btnBack);
        noidung = findViewById(R.id.noidung);
        String truongCode = getIntent().getStringExtra("truong_code");
        String data = getIntent().getStringExtra("data");
        Log.d("Eductest", truongCode + " " + data);
        btnBack.setOnClickListener(v -> finish());
        viewModel = new ViewModelProvider(this).get(EducationModeiDetailViewModel1.class);
        viewModel.getSectionsLiveData().observe(this, content -> {
            noidung.removeAllViews();
            for (int i = 0; i < content.size(); i++) {
                addSection(content.get(i), i);
            }
        });
        viewModel.loadData(truongCode, data);
    }
    private void addSection(Section section, int index) {
        TextView title = addTextview(section.getTitle(), 20, Color.RED, Typeface.DEFAULT_BOLD);
        title.setPadding(0, 16, 0, 8);
        noidung.addView(title);

        if (index == 1) {
            List<Mohinh> testList = new ArrayList<>();
            testList.add(new Mohinh("M01", "Công nghệ thông tin", "5", "3", "Toàn quốc"));
            testList.add(new Mohinh("M02", "Trí tuệ nhân tạo", "5", "3", "Miền Bắc"));
            testList.add(new Mohinh("M03", "Hệ thống thông tin", "4", "6", "Miền Trung"));
            testList.add(new Mohinh("M04", "Phát triển game", "6", "6", "Miền Nam"));
            HorizontalScrollView tableView = TableMohinhHelper.taobang(this, testList);
            noidung.addView(tableView);
        }

        for (String text : section.getContent()) {
            TextView contentView = addTextview(text, 18, Color.BLACK, Typeface.DEFAULT);
            contentView.setPadding(0, 4, 0, 4);
            noidung.addView(contentView);
        }
    }

    private TextView addTextview(String text, float textSize, int textColor, Typeface typeface) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(textSize);
        tv.setTextColor(textColor);
        tv.setTypeface(typeface);
        return tv;
    }
}
