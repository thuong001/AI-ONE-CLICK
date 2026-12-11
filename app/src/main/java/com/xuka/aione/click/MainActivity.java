
package com.xuka.aione.click;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("AI ONE CLICK");
        title.setTextSize(30);
        title.setTextColor(Color.BLUE);
        title.setGravity(Gravity.CENTER);

        Button stop = new Button(this);
        stop.setText("TẮT TẤT CẢ");

        Button add = new Button(this);
        add.setText("+ THÊM ỨNG DỤNG");

        TextView status = new TextView(this);
        status.setText("SẴN SÀNG");
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);

        layout.addView(title);
        layout.addView(stop);
        layout.addView(add);
        layout.addView(status);

        setContentView(layout);

        stop.setOnClickListener(v ->
            status.setText("ĐANG CHỜ CẤU HÌNH")
        );

        add.setOnClickListener(v ->
            status.setText("CHỨC NĂNG CHỌN ỨNG DỤNG")
        );
    }
}
