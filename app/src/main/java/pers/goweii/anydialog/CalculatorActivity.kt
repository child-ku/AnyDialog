package pers.goweii.anydialog

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.android.synthetic.main.activity_calculator.*
import java.math.BigDecimal
import java.math.RoundingMode

class CalculatorActivity : AppCompatActivity(), View.OnClickListener {

    private var currentInput = ""
    private var previousInput = ""
    private var operator = ""
    private var isResultShown = false

    // 计算历史记录
    private val historyList = mutableListOf<CalculationHistory>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)

        // 初始化按键点击事件
        initButtons()
    }

    private fun initButtons() {
        // 数字按键
        btn_0.setOnClickListener(this)
        btn_1.setOnClickListener(this)
        btn_2.setOnClickListener(this)
        btn_3.setOnClickListener(this)
        btn_4.setOnClickListener(this)
        btn_5.setOnClickListener(this)
        btn_6.setOnClickListener(this)
        btn_7.setOnClickListener(this)
        btn_8.setOnClickListener(this)
        btn_9.setOnClickListener(this)

        // 操作符按键
        btn_add.setOnClickListener(this)
        btn_subtract.setOnClickListener(this)
        btn_multiply.setOnClickListener(this)
        btn_divide.setOnClickListener(this)
        btn_percent.setOnClickListener(this)

        // 功能按键
        btn_clear.setOnClickListener(this)
        btn_delete.setOnClickListener(this)
        btn_dot.setOnClickListener(this)
        btn_equal.setOnClickListener(this)
        btn_history.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            // 数字按键
            R.id.btn_0 -> appendNumber("0")
            R.id.btn_1 -> appendNumber("1")
            R.id.btn_2 -> appendNumber("2")
            R.id.btn_3 -> appendNumber("3")
            R.id.btn_4 -> appendNumber("4")
            R.id.btn_5 -> appendNumber("5")
            R.id.btn_6 -> appendNumber("6")
            R.id.btn_7 -> appendNumber("7")
            R.id.btn_8 -> appendNumber("8")
            R.id.btn_9 -> appendNumber("9")

            // 操作符按键
            R.id.btn_add -> setOperator("+")
            R.id.btn_subtract -> setOperator("−")
            R.id.btn_multiply -> setOperator("×")
            R.id.btn_divide -> setOperator("÷")
            R.id.btn_percent -> calculatePercent()

            // 功能按键
            R.id.btn_clear -> clear()
            R.id.btn_delete -> delete()
            R.id.btn_dot -> appendDot()
            R.id.btn_equal -> calculate()
            R.id.btn_history -> showHistory()
        }
    }

    private fun appendNumber(number: String) {
        if (isResultShown) {
            currentInput = number
            isResultShown = false
        } else {
            currentInput += number
        }
        updateResult(currentInput)
    }

    private fun setOperator(op: String) {
        if (currentInput.isNotEmpty()) {
            if (previousInput.isNotEmpty()) {
                // 如果已经有前一个输入，先计算结果
                calculate()
            }
            operator = op
            previousInput = currentInput
            currentInput = ""
            updateHistory("$previousInput $operator")
        }
    }

    private fun calculatePercent() {
        if (currentInput.isNotEmpty()) {
            val value = currentInput.toDouble() / 100
            currentInput = value.toString()
            updateResult(currentInput)
        }
    }

    private fun clear() {
        currentInput = ""
        previousInput = ""
        operator = ""
        updateResult("0")
        updateHistory("")
    }

    private fun delete() {
        if (currentInput.isNotEmpty()) {
            currentInput = currentInput.substring(0, currentInput.length - 1)
            if (currentInput.isEmpty()) {
                updateResult("0")
            } else {
                updateResult(currentInput)
            }
        }
    }

    private fun appendDot() {
        if (!currentInput.contains(".")) {
            if (currentInput.isEmpty()) {
                currentInput = "0."
            } else {
                currentInput += "."
            }
            updateResult(currentInput)
        }
    }

    private fun calculate() {
        if (previousInput.isNotEmpty() && currentInput.isNotEmpty() && operator.isNotEmpty()) {
            try {
                val num1 = previousInput.toDouble()
                val num2 = currentInput.toDouble()
                var result = 0.0

                when (operator) {
                    "+" -> result = num1 + num2
                    "−", "-" -> result = num1 - num2
                    "×", "*" -> result = num1 * num2
                    "÷", "/" -> result = num1 / num2
                }

                // 格式化结果，去掉末尾的.0
                val resultStr = if (result % 1 == 0.0) {
                    result.toLong().toString()
                } else {
                    BigDecimal(result).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
                }

                // 保存到历史记录
                val expression = "$previousInput $operator $currentInput"
                val history = CalculationHistory(
                    id = System.currentTimeMillis(),
                    expression = expression,
                    result = resultStr,
                    timestamp = System.currentTimeMillis()
                )
                historyList.add(0, history) // 最新的记录放在前面

                // 更新显示
                updateResult(resultStr)
                updateHistory(expression)

                // 重置状态
                currentInput = resultStr
                previousInput = ""
                operator = ""
                isResultShown = true
            } catch (e: Exception) {
                updateResult("错误")
            }
        }
    }

    private fun updateResult(text: String) {
        tv_result.text = text
    }

    private fun updateHistory(text: String) {
        tv_history.text = text
    }

    private fun showHistory() {
        val intent = Intent(this, HistoryActivity::class.java)
        intent.putParcelableArrayListExtra("historyList", ArrayList(historyList))
        startActivityForResult(intent, 100)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            // 从历史记录页面返回，更新历史列表
            val updatedList = data?.getParcelableArrayListExtra<CalculationHistory>("historyList")
            if (updatedList != null) {
                historyList.clear()
                historyList.addAll(updatedList)
            }
        }
    }

    companion object {
        // 复制文本到剪贴板
        fun copyToClipboard(context: Context, text: String) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("计算结果", text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "已复制到剪贴板", Toast.LENGTH_SHORT).show()
        }
    }
}