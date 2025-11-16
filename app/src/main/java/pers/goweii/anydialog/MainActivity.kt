package pers.goweii.anydialog

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.android.synthetic.main.activity_main.*
import per.goweii.anydialog.AnyDialog
import java.util.*

class MainActivity : AppCompatActivity(), AlarmAdapter.OnAlarmListener {

    private lateinit var alarmDao: AlarmDao
    private lateinit var alarmAdapter: AlarmAdapter
    private var alarms = mutableListOf<Alarm>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        alarmDao = AlarmDao(this)
        initRecyclerView()
        loadAlarms()

        fab_add_alarm.setOnClickListener {
            showAlarmSetDialog()
        }
    }

    private fun initRecyclerView() {
        rv_alarms.layoutManager = LinearLayoutManager(this)
        alarmAdapter = AlarmAdapter(alarms, this)
        rv_alarms.adapter = alarmAdapter
    }

    private fun loadAlarms() {
        alarms.clear()
        alarms.addAll(alarmDao.getAllAlarms())
        alarmAdapter.notifyDataSetChanged()
    }

    private fun showAlarmSetDialog(alarm: Alarm? = null) {
        val isEditMode = alarm != null

        val dialog = AnyDialog(this, null)
        dialog.style = AnyDialog.Style.CENTER
        dialog.contentRes = R.layout.dialog_alarm_set
        dialog.dataBind = object : AnyDialog.() -> Unit {
            override fun invoke() {
                val timePicker = findViewById<android.widget.TimePicker>(R.id.time_picker)
                val etLabel = findViewById<android.widget.EditText>(R.id.et_label)
                val btnCancel = findViewById<android.widget.Button>(R.id.btn_cancel)
                val btnSave = findViewById<android.widget.Button>(R.id.btn_save)

            timePicker?.setIs24HourView(true)

            if (isEditMode) {
                timePicker?.hour = alarm?.hour ?: 0
                timePicker?.minute = alarm?.minute ?: 0
                etLabel?.setText(alarm?.label)
            } else {
                val calendar = Calendar.getInstance()
                timePicker?.hour = calendar.get(Calendar.HOUR_OF_DAY)
                timePicker?.minute = calendar.get(Calendar.MINUTE)
            }

            btnCancel?.setOnClickListener {
                innerDlg.dismiss()
            }

            btnSave?.setOnClickListener {
                val selectedHour = timePicker?.hour ?: 0
                val selectedMinute = timePicker?.minute ?: 0
                val label = etLabel?.text?.toString()?.trim()

                val newAlarm = if (isEditMode) {
                    alarm?.copy(hour = selectedHour, minute = selectedMinute, label = label)
                } else {
                    Alarm(0, selectedHour, selectedMinute, true, label)
                }

                if (newAlarm != null) {
                    if (isEditMode) {
                        alarmDao.updateAlarm(newAlarm)
                    } else {
                        alarmDao.insertAlarm(newAlarm)
                    }
                    loadAlarms()
                }
                innerDlg.dismiss()
            }
        }
        dialog.show()
    }

    private fun showDeleteConfirmDialog(alarm: Alarm) {
        val deleteDialog = AnyDialog(this, null)
        deleteDialog.style = AnyDialog.Style.CENTER
        deleteDialog.contentRes = R.layout.dialog_confirm_delete
        deleteDialog.dataBind = object : AnyDialog.() -> Unit {
            override fun invoke() {
                val btnCancel = findViewById<android.widget.Button>(R.id.btn_cancel)
                val btnConfirm = findViewById<android.widget.Button>(R.id.btn_confirm)

            btnCancel?.setOnClickListener {
                innerDlg.dismiss()
            }

            btnConfirm?.setOnClickListener {
                alarmDao.deleteAlarm(alarm.id)
                loadAlarms()
                innerDlg.dismiss()
            }
        }
        deleteDialog.show()
    }

    override fun onAlarmClick(alarm: Alarm) {
        showAlarmSetDialog(alarm)
    }

    override fun onAlarmToggle(alarm: Alarm, isEnabled: Boolean) {
        val updatedAlarm = alarm.copy(isEnabled = isEnabled)
        alarmDao.updateAlarm(updatedAlarm)
    }

    override fun onAlarmDelete(alarm: Alarm) {
        showDeleteConfirmDialog(alarm)
    }
}
