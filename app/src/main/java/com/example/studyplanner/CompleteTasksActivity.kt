package com.example.studyplanner

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CompletedTasksActivity : AppCompatActivity() {

    private lateinit var database: DatabaseHelper

    private val purple = Color.parseColor("#7651AE")
    private val darkPurple = Color.parseColor("#29213D")
    private val gray = Color.parseColor("#777777")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_completed_tasks)

        database = DatabaseHelper(this)

        findViewById<TextView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        loadCompletedTasks()
    }

    override fun onResume() {
        super.onResume()
        loadCompletedTasks()
    }

    private fun loadCompletedTasks() {

        val container =
            findViewById<LinearLayout>(R.id.completedTaskContainer)

        container.removeAllViews()

        val completedTasks = database.getAllTasks()
            .filter { it.isDone }

        findViewById<TextView>(R.id.txtCompletedCount).text =
            "${completedTasks.size} tugas telah diselesaikan"

        if (completedTasks.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "Belum ada tugas yang selesai."
                textSize = 14f
                setTextColor(gray)
                gravity = Gravity.CENTER
                setPadding(dp(20), dp(35), dp(20), dp(35))
            }

            container.addView(emptyText)
            return
        }

        for (task in completedTasks) {

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(18), dp(16), dp(18), dp(16))
                background = roundedBackground(Color.WHITE, 18)
                elevation = dp(3).toFloat()
            }

            val title = TextView(this).apply {
                text = task.title
                textSize = 16f
                setTextColor(darkPurple)
                setTypeface(null, Typeface.BOLD)
            }

            card.addView(title)

            val course = TextView(this).apply {
                text = "Mata kuliah: ${task.course}"
                textSize = 13f
                setTextColor(gray)
                setPadding(0, dp(7), 0, dp(10))
            }

            card.addView(course)

            val divider = android.view.View(this).apply {
                setBackgroundColor(Color.parseColor("#EEEAF5"))
            }

            card.addView(
                divider,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                )
            )

            val deadline = TextView(this).apply {
                text = "Deadline: ${task.deadline}"
                textSize = 13f
                setTextColor(darkPurple)
                setPadding(0, dp(10), 0, dp(8))
            }

            card.addView(deadline)

            val status = TextView(this).apply {
                text = "✓  Selesai"
                textSize = 12f
                setTextColor(Color.parseColor("#4B8B68"))
                setTypeface(null, Typeface.BOLD)
                setPadding(dp(10), dp(6), dp(10), dp(6))
                background = roundedBackground(
                    Color.parseColor("#E8F5EC"), 30
                )
            }

            card.addView(status)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(14)
            }

            container.addView(card, params)
        }
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
