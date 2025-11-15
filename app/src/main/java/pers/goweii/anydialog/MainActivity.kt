package pers.goweii.anydialog

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import per.goweii.anydialog.AnyDialog
import pers.goweii.anydialog.db.ScreenshotDao
import pers.goweii.anydialog.db.ScreenshotRecord

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var statusText: TextView
    private lateinit var enableBtn: Button
    private lateinit var screenshotDao: ScreenshotDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_screenshot_list)

        screenshotDao = ScreenshotDao(this)

        recyclerView = findViewById(R.id.recyclerView)
        statusText = findViewById(R.id.statusText)
        enableBtn = findViewById(R.id.enableBtn)

        recyclerView.layoutManager = LinearLayoutManager(this)

        checkAccessibilityService()
        loadScreenshotRecords()

        enableBtn.setOnClickListener {
            navigateToAccessibilitySettings()
        }
    }

    private fun checkAccessibilityService() {
        val isEnabled = isAccessibilityServiceEnabled(ScreenshotService::class.java)
        if (isEnabled) {
            statusText.text = "已开启"
            enableBtn.visibility = View.GONE
        } else {
            statusText.text = "未开启"
            enableBtn.visibility = View.VISIBLE
        }
    }

    private fun isAccessibilityServiceEnabled(serviceClass: Class<*>): Boolean {
        val accessibilityManager = getSystemService(ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager
        val enabledServices = accessibilityManager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        for (enabledService in enabledServices) {
            val enabledServiceInfo = enabledService.resolveInfo.serviceInfo
            if (enabledServiceInfo.packageName == packageName && enabledServiceInfo.name == serviceClass.name) {
                return true
            }
        }
        return false
    }

    private fun navigateToAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }

    private fun loadScreenshotRecords() {
        val records = screenshotDao.getAllRecords()
        val adapter = ScreenshotAdapter(records)
        adapter.setOnDeleteClickListener { record ->
            showDeleteConfirmationDialog(record)
        }
        recyclerView.adapter = adapter
    }

    private fun showDeleteConfirmationDialog(record: ScreenshotRecord) {
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_def
            clickDismiss(R.id.tv_close)
            bindData {
                find<TextView>(R.id.tv_title)?.text = "删除确认"
                find<TextView>(R.id.tv_content)?.text = "确定要删除这条截屏记录吗？"
                find<Button>(R.id.btn_positive)?.let { btn ->
                    btn.text = "删除"
                    btn.visibility = View.VISIBLE
                    btn.setOnClickListener {
                        deleteScreenshotRecord(record)
                        dismiss()
                    }
                }
                find<Button>(R.id.btn_negative)?.let { btn ->
                    btn.text = "取消"
                    btn.visibility = View.VISIBLE
                    btn.setOnClickListener {
                        dismiss()
                    }
                }
            }
        }.show()
    }

    private fun deleteScreenshotRecord(record: ScreenshotRecord) {
        screenshotDao.deleteRecord(record.id)
        // 删除本地文件
        val file = java.io.File(record.imagePath)
        if (file.exists()) {
            file.delete()
        }
        // 重新加载列表
        loadScreenshotRecords()
    }

    override fun onResume() {
        super.onResume()
        checkAccessibilityService()
    }
}