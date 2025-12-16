package com.example.myapplication.ui.Intro;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.myapplication.R;
import com.example.myapplication.ui.login.LoginActivity;

public class OnboardActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private LinearLayout dotsLayout;
    private Button btnNext, btnGetStarted;
    private TextView[] dots;
    private Handler handler = new Handler();
    private Runnable autoNextRunnable;
    private int currentPage = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboard);

        initViews();
        setupViewPager();
        setupAutoTransition();
    }

    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        dotsLayout = findViewById(R.id.dotsLayout);
        btnNext = findViewById(R.id.btnNext);
        btnGetStarted = findViewById(R.id.btnGetStarted);
        
        btnGetStarted.setVisibility(View.GONE);
    }

    private void setupViewPager() {
        OnboardAdapter adapter = new OnboardAdapter(this);
        viewPager.setAdapter(adapter);

        
        createDots(3);

        
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                currentPage = position;
                updateDots(position);
                updateButtons();
                resetAutoTransition();
            }
        });


        btnNext.setOnClickListener(v -> nextPage());
        btnGetStarted.setOnClickListener(v -> {
            startActivity(new Intent(OnboardActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void createDots(int count) {
        dots = new TextView[count];
        dotsLayout.removeAllViews();

        for (int i = 0; i < count; i++) {
            dots[i] = new TextView(this);
            dots[i].setText("●");
            dots[i].setTextSize(16);
            dots[i].setTextColor(getResources().getColor(android.R.color.darker_gray));
            dotsLayout.addView(dots[i]);
        }
        updateDots(0);
    }

    private void updateDots(int index) {
        for (int i = 0; i < dots.length; i++) {
            dots[i].setTextColor(
                    i == index ?
                            getResources().getColor(R.color.orange) :
                            getResources().getColor(android.R.color.darker_gray)
            );
        }
    }

    private void updateButtons() {
        if (currentPage == 2) {
            btnGetStarted.setVisibility(View.VISIBLE);
            btnNext.setVisibility(View.GONE);
        } else {
            btnGetStarted.setVisibility(View.GONE);
            btnNext.setVisibility(View.VISIBLE);
        }
    }

    private void nextPage() {
        if (currentPage < 2) {
            currentPage++;
            viewPager.setCurrentItem(currentPage, true);
        } else {
            startActivity(new Intent(OnboardActivity.this, LoginActivity.class));
            finish();
        }
    }

    private void setupAutoTransition() {
        autoNextRunnable = () -> {
            if (currentPage < 2) {
                nextPage();
            }
        };
        resetAutoTransition();
    }

    private void resetAutoTransition() {
        handler.removeCallbacks(autoNextRunnable);
        handler.postDelayed(autoNextRunnable, 3000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(autoNextRunnable);
    }
}
