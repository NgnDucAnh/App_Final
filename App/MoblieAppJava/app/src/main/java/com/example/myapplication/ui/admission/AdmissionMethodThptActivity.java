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
import com.example.myapplication.model.ProgramScore;

import java.util.List;

public class AdmissionMethodThptActivity extends AppCompatActivity {

    private ThptViewModel viewModel;
    private ViewGroup scoresContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admission_method_thpt);

        viewModel = new ViewModelProvider(this).get(ThptViewModel.class);

        setupToolbar();

        scoresContainer = findViewById(R.id.llScoresContainer);

        observeViewModel();

        String schoolId = getIntent().getStringExtra("truong_code");
        viewModel.loadAdmissionScores(schoolId);
    }

    private void setupToolbar() {
        ImageButton back = findViewById(R.id.viewTopbar).findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());
        ((TextView) findViewById(R.id.tvTitle)).setText("Phương thức xét tuyển TN THPT");
    }

    private void observeViewModel() {
        viewModel.getProgramScores().observe(this, programScores -> {
            if (programScores != null) {
                populateScores(programScores);
            }
        });
    }

    private void populateScores(List<ProgramScore> scores) {
        scoresContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (ProgramScore score : scores) {
            View rowView = inflater.inflate(R.layout.item_program_score, scoresContainer, false);

            TextView tvName = rowView.findViewById(R.id.tvName);
            TextView tvCode = rowView.findViewById(R.id.tvCode);
            TextView tvCombo = rowView.findViewById(R.id.tvCombo);
            TextView tvScore = rowView.findViewById(R.id.tvScore);


            tvName.setText(score.name);
            tvCode.setText(score.code);
            tvCombo.setText(score.combo);
            tvScore.setText(score.score);


            scoresContainer.addView(rowView);
        }
    }
}