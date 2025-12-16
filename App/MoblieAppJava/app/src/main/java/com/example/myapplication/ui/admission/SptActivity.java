package com.example.myapplication.ui.admission;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.R;
import com.example.myapplication.model.DgnlProgramScore;

import java.util.List;

public class SptActivity extends AppCompatActivity {

    private SptViewModel viewModel;
    private ViewGroup scoresContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admission_spt);

        viewModel = new ViewModelProvider(this).get(SptViewModel.class);

        setupToolbar();

        scoresContainer = findViewById(R.id.llScoresContainer);

        observeViewModel();

        String schoolId = getIntent().getStringExtra("truong_code");
        viewModel.loadSptScores(schoolId);
    }

    private void setupToolbar() {
        ImageButton back = findViewById(R.id.viewTopbar).findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        ((TextView) findViewById(R.id.tvTitle)).setText("Phương thức xét tuyển DGNL ĐH Sư Phạm HN");
    }

    private void observeViewModel() {
        viewModel.getSptScores().observe(this, sptScores -> {
            if (sptScores != null) {
                populateScores(sptScores);
            }
        });
    }

    private void populateScores(List<DgnlProgramScore> scores) {
        scoresContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (DgnlProgramScore score : scores) {

            View rowView = inflater.inflate(R.layout.item_program_score_dgnlhn, scoresContainer, false);

            TextView tvName = rowView.findViewById(R.id.tvName);
            TextView tvCode = rowView.findViewById(R.id.tvCode);
            TextView tvScore = rowView.findViewById(R.id.tvScore);

            tvName.setText(score.name);
            tvCode.setText(score.code);
            tvScore.setText(score.score);

            scoresContainer.addView(rowView);
        }
    }
}