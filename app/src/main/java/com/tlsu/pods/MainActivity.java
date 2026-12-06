package com.tlsu.pods;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final int ink = Color.rgb(30, 34, 42);
    private final int muted = Color.rgb(112, 119, 130);
    private final int accent = Color.rgb(35, 112, 224);
    private final int surface = Color.WHITE;
    private final int background = Color.rgb(245, 247, 250);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        setContentView(buildPage());
    }

    private View buildPage() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(background);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(34), dp(22), dp(28));
        scroll.addView(page);

        TextView eyebrow = text("OPAirPods · ColorOS 16", 13, muted, false);
        page.addView(eyebrow);
        TextView title = text("设备控制中心", 29, ink, true);
        LinearLayout.LayoutParams titleLp = params(-1, -2);
        titleLp.topMargin = dp(8);
        page.addView(title, titleLp);
        TextView subtitle = text("为 AirPods 提供更多系统级控制体验", 14, muted, false);
        LinearLayout.LayoutParams subLp = params(-1, -2);
        subLp.topMargin = dp(7);
        page.addView(subtitle, subLp);

        LinearLayout status = card();
        LinearLayout.LayoutParams cardLp = params(-1, -2);
        cardLp.topMargin = dp(26);
        page.addView(status, cardLp);
        status.addView(text("模块使用状态", 16, ink, true));
        TextView state = text("需要在 LSPosed 中手动启用", 15, accent, true);
        LinearLayout.LayoutParams stateLp = params(-1, -2);
        stateLp.topMargin = dp(13);
        status.addView(state, stateLp);
        TextView hint = text("安装应用不代表模块已经生效。启用模块后，按提示重启系统或相关进程。", 13, muted, false);
        LinearLayout.LayoutParams hintLp = params(-1, -2);
        hintLp.topMargin = dp(8);
        status.addView(hint, hintLp);

        LinearLayout features = card();
        LinearLayout.LayoutParams featureLp = params(-1, -2);
        featureLp.topMargin = dp(14);
        page.addView(features, featureLp);
        features.addView(text("功能说明", 16, ink, true));
        addFeature(features, "AirPods 连接与设备识别");
        addFeature(features, "电池与充电盒信息");
        addFeature(features, "音频、聆听模式及空间音频相关扩展");
        addFeature(features, "头部动作与快捷控制（取决于设备和系统支持）");

        TextView setupTitle = text("首次使用", 16, ink, true);
        LinearLayout.LayoutParams setupLp = params(-1, -2);
        setupLp.topMargin = dp(22);
        page.addView(setupTitle, setupLp);
        addStep(page, "01", "打开 LSPosed 管理器，找到 OPAirPods / ColorPods 模块并启用。");
        addStep(page, "02", "根据模块要求选择作用域，确保包含相关蓝牙或设备服务。");
        addStep(page, "03", "重启设备或相关系统进程，再连接 AirPods 测试。");

        Button bluetooth = new Button(this);
        bluetooth.setText("打开蓝牙设置");
        bluetooth.setTextColor(Color.WHITE);
        bluetooth.setAllCaps(false);
        bluetooth.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        LinearLayout.LayoutParams buttonLp = params(-1, dp(50));
        buttonLp.topMargin = dp(22);
        page.addView(bluetooth, buttonLp);
        bluetooth.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
            } catch (Exception ignored) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        });

        Button appInfo = new Button(this);
        appInfo.setText("应用信息");
        appInfo.setAllCaps(false);
        LinearLayout.LayoutParams infoLp = params(-1, dp(48));
        infoLp.topMargin = dp(8);
        page.addView(appInfo, infoLp);
        appInfo.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        });

        TextView footer = text("当前版本：1.0.0-cos16 · ColorOS 16 适配测试版", 12, muted, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerLp = params(-1, -2);
        footerLp.topMargin = dp(22);
        page.addView(footer, footerLp);
        return scroll;
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(18), dp(18), dp(18));
        box.setBackgroundColor(surface);
        return box;
    }

    private void addFeature(LinearLayout parent, String label) {
        TextView row = text("•  " + label, 14, muted, false);
        LinearLayout.LayoutParams lp = params(-1, -2);
        lp.topMargin = dp(11);
        parent.addView(row, lp);
    }

    private void addStep(LinearLayout parent, String number, String description) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(12), 0, dp(4));
        TextView badge = text(number, 13, accent, true);
        row.addView(badge, params(dp(34), -2));
        TextView body = text(description, 14, ink, false);
        row.addView(body, new LinearLayout.LayoutParams(0, -2, 1));
        parent.addView(row);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
