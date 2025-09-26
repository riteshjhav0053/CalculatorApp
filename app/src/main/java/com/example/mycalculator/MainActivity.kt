    package com.example.mycalculator

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    var lastNumeric: Boolean = false
    var lastDot: Boolean = false



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    fun onDigit(view: View){
        val tvInput = findViewById<TextView>(R.id.tvInput)
        val button = view as Button
        val digit = button.text.toString()
        if (tvInput.text.toString() == "0") {
            tvInput.text = digit   // replace "0" with first digit
        } else {
            tvInput.append(digit)  // append normally
        }
        lastNumeric = true
    }

    fun onClear(view: View){
        val tvInput = findViewById<TextView>(R.id.tvInput)
        tvInput.text = ""
    }

    fun onEqual(view: View) {
        if (lastNumeric) {
            val tvInput = findViewById<TextView>(R.id.tvInput)
            var tvValue = tvInput.text.toString()
            var prefix = ""

            try {
                if (tvValue.startsWith("-")) {
                    prefix = "-"
                    tvValue = tvValue.substring(1)
                }
                if (tvValue.contains("-")) {
                    val splitValue = tvValue.split("-")
                    var one = splitValue[0]
                    var two = splitValue[1]

                    if (!prefix.isEmpty()) {
                        one = prefix + one
                    }

                    tvInput.text = removeZeroAfterDot((one.toDouble() - two.toDouble()).toString())
                } else if (tvValue.contains("+")) {
                    val splitValue = tvValue.split("+")
                    var one = splitValue[0]
                    var two = splitValue[1]

                    if (!prefix.isEmpty()) {
                        one = prefix + one
                    }

                    tvInput.text = removeZeroAfterDot((one.toDouble() + two.toDouble()).toString())
                } else if (tvValue.contains("×")) {
                    val splitValue = tvValue.split("×")
                    var one = splitValue[0]
                    var two = splitValue[1]

                    if (!prefix.isEmpty()) {
                        one = prefix + one
                    }

                    tvInput.text = removeZeroAfterDot((one.toDouble() * two.toDouble()).toString())
                } else if (tvValue.contains("÷")) {
                    val splitValue = tvValue.split("÷")
                    var one = splitValue[0]
                    var two = splitValue[1]

                    if (!prefix.isEmpty()) {
                        one = prefix + one
                    }
                    tvInput.text = removeZeroAfterDot((one.toDouble() / two.toDouble()).toString())
                }
            }
            catch (e: ArithmeticException) {
                e.printStackTrace()
            }
            lastNumeric = true
            lastDot = tvInput.text.contains(".")
        }
    }

    private fun removeZeroAfterDot(result: String): String {
        var value = result
        if (result.contains(".0")) {
            value = result.substring(0, result.length - 2)
        }
        return value
    }

    fun onOperator(view: View) {
        val tvInput = findViewById<TextView>(R.id.tvInput)
        val operator = (view as Button).text.toString()
        val current = tvInput.text.toString()

        if (current == "0" && operator == "-") {
            // ✅ allow starting negative number
            tvInput.text = "-"
            lastNumeric = false
            lastDot = false
        }
//        else if (lastNumeric && !isOperatorAdded(tvInput.text.toString())) {
//            tvInput.append(operator)
//            lastNumeric = false
//            lastDot = false
//        }
        else if (lastNumeric) {
            if (isOperatorAdded(current)) {
                // ✅ already has an operator → calculate first
                val result = evaluate(current)
                tvInput.text = removeZeroAfterDot(result.toString()) + operator
            } else {
                // ✅ first operator
                tvInput.append(operator)
            }
            lastNumeric = false
            lastDot = false
        }
    }

    fun onDot(view: View) {
        val tvInput = findViewById<TextView>(R.id.tvInput)
        if (lastNumeric && !lastDot) {
            tvInput.append(".")
            lastNumeric = false
            lastDot = true
        }
    }
    private fun isOperatorAdded(value: String): Boolean {
        return if (value.startsWith("-")) {
            value.drop(1).contains("÷") || value.drop(1).contains("×")
                    || value.drop(1).contains("+") || value.drop(1).contains("-")
        } else {
            value.contains("÷") || value.contains("×")
                    || value.contains("+") || value.contains("-")
        }
    }
    fun onBackspace(view: View) {
        val tvInput = findViewById<TextView>(R.id.tvInput)
        val value = tvInput.text.toString()

        if (value.isNotEmpty() && value != "0") {
            // remove last character
            tvInput.text = value.substring(0, value.length - 1)

            // if nothing left, reset to "0"
            if (tvInput.text.isEmpty()) {
                tvInput.text = "0"
            }
        }
    }

    private fun evaluate(expression: String): Double {
        return try {
            // Handle simple 2-number expressions like "5+3" or "-4*2"
            val operator = when {
                expression.contains("+") -> "+"
                expression.contains("-") -> "-"
                expression.contains("×") -> "×"
                expression.contains("÷") -> "÷"
                else -> null
            }

            operator?.let {
                val parts = expression.split(it)
                if (parts.size == 2) {
                    val one = parts[0].toDouble()
                    val two = parts[1].toDouble()
                    return when (it) {
                        "+" -> one + two
                        "-" -> one - two
                        "×" -> one * two
                        "÷" -> one / two
                        else -> 0.0
                    }
                }
            }
            expression.toDouble() // fallback if no operator
        } catch (e: Exception) {
            0.0
        }
    }

}