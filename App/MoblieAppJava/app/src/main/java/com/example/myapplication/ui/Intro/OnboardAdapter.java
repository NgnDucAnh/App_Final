package com.example.myapplication.ui.Intro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;

public class OnboardAdapter extends RecyclerView.Adapter<OnboardAdapter.ViewHolder> {

    private final OnboardActivity activity;

    public OnboardAdapter(OnboardActivity activity) {
        this.activity = activity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboard, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bindData(position);
    }

    @Override
    public int getItemCount() {
        return 3;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivBackground;
        TextView tvTitle, tvDescription;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBackground = itemView.findViewById(R.id.ivBackground);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }

        void bindData(int position) {
            switch (position) {
                case 0:

                    ivBackground.setImageResource(R.drawable.img_onboard1);
                    tvTitle.setText("Thấu hiểu chính mình");
                    tvDescription.setText("Bạn đang mông lung giữa ngã rẽ cuộc đời?\nHãy bắt đầu hành trình khám phá tính cách\nvà năng lực cốt lõi của bản thân.");
                    break;
                case 1:

                    ivBackground.setImageResource(R.drawable.img_onboard2);
                    tvTitle.setText("Chọn đúng ngành");
                    tvDescription.setText("Đừng chọn đại, hãy chọn đúng.\nHệ thống phân tích dữ liệu sẽ kết nối\nđam mê của bạn với ngành nghề phù hợp nhất.");
                    break;
                case 2:

                    ivBackground.setImageResource(R.drawable.img_onboard3);
                    tvTitle.setText("Kiến tạo tương lai");
                    tvDescription.setText("Cánh cửa Đại học không còn xa vời.\nTrang bị hành trang vững chắc để\ntự tin bước vào ngôi trường mơ ước.");
                    break;
            }
        }
    }
}