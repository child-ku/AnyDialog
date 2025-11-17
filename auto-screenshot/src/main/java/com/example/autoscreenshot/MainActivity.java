package com.example.autoscreenshot;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Button btnEnableAccessibility;
    private Button btnStartService;
    private Button btnStopService;
    private ListView listScreenshots;
    private DBHelper dbHelper;
    private ScreenshotAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initDB();
        initListeners();
        loadScreenshotList();
    }

    private void initViews() {
        btnEnableAccessibility = findViewById(R.id.btn_enable_accessibility);
        btnStartService = findViewById(R.id.btn_start_service);
        btnStopService = findViewById(R.id.btn_stop_service);
        listScreenshots = findViewById(R.id.list_screenshots);
    }

    private void initDB() {
        dbHelper = new DBHelper(this);
    }

    private void initListeners() {
        btnEnableAccessibility.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAccessibilitySettings();
            }
        });

        btnStartService.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isAccessibilityServiceEnabled()) {
                    startScreenshotService();
                } else {
                    Toast.makeText(MainActivity.this, R.string.msg_accessibility_not_enabled, Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnStopService.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopScreenshotService();
            }
        });
    }

    // 打开无障碍设置
    private void openAccessibilitySettings() {
        Intent intent = new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS);
        startActivity(intent);
    }

    // 检查无障碍服务是否已开启
    private boolean isAccessibilityServiceEnabled() {
        int accessibilityEnabled = 0;
        final String service = getPackageName() + ".AutoScreenshotService";
        try {
            accessibilityEnabled = android.provider.Settings.Secure.getInt(
                    getContentResolver(),
                    android.provider.Settings.Secure.ACCESSIBILITY_ENABLED);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (accessibilityEnabled == 1) {
            String services = android.provider.Settings.Secure.getString(
                    getContentResolver(),
                    android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            return services != null && services.toLowerCase().contains(service.toLowerCase());
        } else {
            return false;
        }
    }

    // 启动截图服务
    private void startScreenshotService() {
        Intent intent = new Intent(this, ScreenshotService.class);
        startService(intent);
        Toast.makeText(this, "自动截图服务已启动", Toast.LENGTH_SHORT).show();
    }

    // 停止截图服务
    private void stopScreenshotService() {
        Intent intent = new Intent(this, ScreenshotService.class);
        stopService(intent);
        Toast.makeText(this, "自动截图服务已停止", Toast.LENGTH_SHORT).show();
    }

    // 加载截图记录列表
    private void loadScreenshotList() {
        List<ScreenshotRecord> records = dbHelper.getAllScreenshots();
        adapter = new ScreenshotAdapter(this, records, dbHelper);
        listScreenshots.setAdapter(adapter);
    }

    // 更新截图列表
    public void updateScreenshotList() {
        List<ScreenshotRecord> records = dbHelper.getAllScreenshots();
        adapter.clear();
        adapter.addAll(records);
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadScreenshotList();
    }
}
