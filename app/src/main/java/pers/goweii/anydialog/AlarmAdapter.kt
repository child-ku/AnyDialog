package pers.goweii.anydialog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.recyclerview.widget.RecyclerView
import kotlinx.android.synthetic.main.item_alarm.view.*

class AlarmAdapter(private val alarms: List<Alarm>, private val listener: OnAlarmListener) : RecyclerView.Adapter<AlarmAdapter.AlarmViewHolder>() {

    interface OnAlarmListener {
        fun onAlarmClick(alarm: Alarm)
        fun onAlarmToggle(alarm: Alarm, isEnabled: Boolean)
        fun onAlarmDelete(alarm: Alarm)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlarmViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_alarm, parent, false)
        return AlarmViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlarmViewHolder, position: Int) {
        val alarm = alarms[position]
        holder.bind(alarm)
    }

    override fun getItemCount(): Int {
        return alarms.size
    }

    inner class AlarmViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(alarm: Alarm) {
            itemView.tv_time.text = alarm.getTimeString()
            itemView.tv_label.text = alarm.label ?: ""
            itemView.sw_enabled.isChecked = alarm.isEnabled

            itemView.setOnClickListener {
                listener.onAlarmClick(alarm)
            }

            itemView.sw_enabled.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener {
                _, isChecked -> listener.onAlarmToggle(alarm, isChecked)
            })

            itemView.iv_delete.setOnClickListener {
                listener.onAlarmDelete(alarm)
            }
        }
    }
}
