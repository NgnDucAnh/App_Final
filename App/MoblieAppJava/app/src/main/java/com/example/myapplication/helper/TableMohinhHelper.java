package com.example.myapplication.helper;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.HorizontalScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import com.example.myapplication.model.Mohinh;

import java.util.List;

public class TableMohinhHelper {

    private static void taoHang(TableLayout tableLayout, String[] texts, boolean isHeader) {
        TableRow row = new TableRow(tableLayout.getContext());
        row.setPadding(0, 8, 0, 8);

        for (String t : texts) {
            TextView cell = taoO(tableLayout, t, isHeader);
            row.addView(cell);
        }
        if (isHeader) {
            row.setBackgroundColor(Color.parseColor("#ff5f1f"));
        } else {
            row.setBackgroundColor(Color.parseColor("#FFFFFFFF"));
        }
        tableLayout.addView(row);
    }

    private static TextView taoO(TableLayout tableLayout, String text, boolean isHeader) {
        TextView tv = new TextView(tableLayout.getContext());
        tv.setText(text);
        tv.setPadding(24, 16, 24, 16);
        tv.setTextSize(14);
        tv.setTextColor(Color.BLACK);
        tv.setGravity(Gravity.CENTER);
        tv.setTypeface(isHeader ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        return tv;
    }

    public static HorizontalScrollView taobang(Context context, List<Mohinh> dataList) {
        TableLayout tableLayout = new TableLayout(context);
        tableLayout.setStretchAllColumns(true);
        taoHang(tableLayout, new String[]{"TT", "Mã ngành", "Ngành đào tạo", "BVH", "BVS", "Phạm vi"}, true);
        for (int i = 0; i < dataList.size(); i++) {
            Mohinh nganh = dataList.get(i);
            taoHang(tableLayout, new String[]{
                    String.valueOf(i + 1),
                    nganh.getId(),
                    nganh.getName(),
                    String.valueOf(nganh.getBvh()),
                    String.valueOf(nganh.getBvs()),
                    nganh.getPhamvi()
            }, false);
        }
        HorizontalScrollView scrollView = new HorizontalScrollView(context);
        scrollView.setHorizontalScrollBarEnabled(true);
        scrollView.addView(tableLayout);

        return scrollView;
    }
}