
package com.example.studyplanner
import android.graphics.drawable.GradientDrawable
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var database: DatabaseHelper

    private val purple = Color.parseColor("#7651AE")
    private val darkPurple = Color.parseColor("#29213D")
    private val gray = Color.parseColor("#777777")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        database = DatabaseHelper(this)

        val btnAdd = findViewById<Button>(R.id.btnAddTask)
        val btnSchedule = findViewById<Button>(R.id.btnManageSchedule)
        val cardCompleted = findViewById<LinearLayout>(R.id.cardCompleted)

        cardCompleted.setOnClickListener {
            startActivity(
                Intent(this, CompletedTasksActivity::class.java)
            )
        }

        btnAdd.setOnClickListener {
            startActivity(
                Intent(this, AddTaskActivity::class.java)
            )
        }

        btnSchedule.setOnClickListener {
            startActivity(
                Intent(this, ScheduleActivity::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        loadTodaySchedule()
        loadTasks()
    }

    // ==============================
    // JADWAL KULIAH HARI INI
    // ==============================


    private fun loadTodaySchedule() {

        val container =
            findViewById<LinearLayout>(R.id.todayScheduleContainer)

        container.removeAllViews()

        val calendar = Calendar.getInstance()

        val dayFormat = SimpleDateFormat(
            "EEEE",
            Locale.forLanguageTag("id-ID")
        )

        val todayName = dayFormat.format(calendar.time)

        val todaySchedules =
            database.getTodaySchedules(todayName)

        if (todaySchedules.isEmpty()) {

            val emptyText = TextView(this).apply {
                text = "Belum ada jadwal kuliah hari ini 🎉"
                textSize = 13f
                setTextColor(gray)
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(15), dp(8), dp(15))
            }

            container.addView(emptyText)
            return
        }

        for ((index, sch) in todaySchedules.withIndex()) {

            // Baris jadwal
            val scheduleRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(5), 0, dp(5))
            }

            // Garis aksen ungu
            val accent = View(this).apply {
                setBackground(
                    roundedBackground(purple, 10)
                )
            }

            val accentParams = LinearLayout.LayoutParams(
                dp(4),
                dp(43)
            ).apply {
                marginEnd = dp(12)
            }

            scheduleRow.addView(accent, accentParams)

            // Bagian informasi jadwal
            val infoLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }

            val courseName = TextView(this).apply {
                text = sch.course
                textSize = 14f
                setTextColor(darkPurple)
                setTypeface(null, Typeface.BOLD)
            }

            infoLayout.addView(courseName)

            val detail = TextView(this).apply {
                text = "◷  ${sch.time}     •     ${sch.room}"
                textSize = 12f
                setTextColor(gray)
                setPadding(0, dp(5), 0, 0)
            }

            infoLayout.addView(detail)

            scheduleRow.addView(
                infoLayout,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            val rowParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            container.addView(scheduleRow, rowParams)

            // Garis pemisah antarjadwal
            if (index < todaySchedules.size - 1) {

                val divider = View(this).apply {
                    setBackgroundColor(
                        Color.parseColor("#EEEAF5")
                    )
                }

                val dividerParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                ).apply {
                    topMargin = dp(8)
                    bottomMargin = dp(8)
                }

                container.addView(divider, dividerParams)
            }
        }
    }


    // ==============================
    // DASHBOARD TUGAS
    // ==============================


    private fun loadTasks() {

        val container = findViewById<LinearLayout>(R.id.taskContainer)
        val txtTotal = findViewById<TextView>(R.id.txtTotal)
        val txtCompleted = findViewById<TextView>(R.id.txtCompleted)

        val tasks = database.getAllTasks()

        val completedTasks = tasks.count { it.isDone }
        val unfinishedTasks = tasks.filter { !it.isDone }

        txtTotal.text = unfinishedTasks.size.toString()
        txtCompleted.text = completedTasks.toString()

        container.removeAllViews()

        // Header jumlah tugas belum selesai
        val pendingText = TextView(this).apply {
            text = "${unfinishedTasks.size} tugas belum selesai"
            textSize = 15f
            setTextColor(darkPurple)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(4), dp(8), dp(4), dp(14))
        }

        container.addView(pendingText)

        // Pengingat deadline terdekat
        showDeadlineReminder(container, unfinishedTasks)

        // Tampilan jika belum ada tugas
        if (unfinishedTasks.isEmpty()) {

            val emptyText = TextView(this).apply {
                text = if (tasks.isEmpty()) {
                    "Belum ada tugas.\nYuk, tambahkan tugas pertamamu!"
                } else {
                    "Hebat! Semua tugas sudah selesai 🎉"
                }

                textSize = 15f
                setTextColor(gray)
                gravity = Gravity.CENTER
                setPadding(dp(20), dp(28), dp(20), dp(28))
            }

            container.addView(emptyText)
            return
        }

        // Menampilkan kartu tugas
        for (task in unfinishedTasks) {

            val priorityText = if (task.priority.isNotEmpty()) {
                task.priority
            } else {
                DatabaseHelper.calculatePriorityFromDeadline(task.deadline)
            }

            val daysLeft = getDeadlineDays(task.deadline)

            val priorityColor = when {
                daysLeft < 0L -> Color.parseColor("#D9534F")
                daysLeft <= 1L -> Color.parseColor("#E57373")
                daysLeft <= 3L -> Color.parseColor("#E89B35")
                else -> purple
            }

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(18), dp(16), dp(18), dp(16))
                background = roundedBackground(Color.WHITE, 20)
                elevation = dp(3).toFloat()
            }

            // Baris nama tugas
            val title = TextView(this).apply {
                text = task.title
                textSize = 17f
                setTextColor(darkPurple)
                setTypeface(null, Typeface.BOLD)
            }

            card.addView(title)

            // Mata kuliah
            val course = TextView(this).apply {
                text = "Mata kuliah: ${task.course}"
                textSize = 13f
                setTextColor(gray)
                setPadding(0, dp(7), 0, dp(12))
            }

            card.addView(course)

            // Garis pemisah
            val divider = View(this).apply {
                setBackgroundColor(Color.parseColor("#EEEAF5"))
            }

            card.addView(
                divider,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                )
            )

            // Baris deadline
            val deadline = TextView(this).apply {
                text = "📅  ${task.deadline}"
                textSize = 13f
                setTextColor(darkPurple)
                setPadding(0, dp(12), 0, dp(8))
            }

            card.addView(deadline)

            // Baris prioritas dan status
            val bottomRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val priority = TextView(this).apply {
                text = "● $priorityText"
                textSize = 12f
                setTextColor(priorityColor)
                setTypeface(null, Typeface.BOLD)
                setPadding(dp(10), dp(6), dp(10), dp(6))
                background = roundedBackground(
                    Color.parseColor("#F1EBFA"), 30
                )
            }

            bottomRow.addView(priority)

            val status = TextView(this).apply {
                text = "Belum selesai"
                textSize = 12f
                setTextColor(gray)
                setPadding(dp(10), 0, 0, 0)
            }

            bottomRow.addView(status)

            card.addView(bottomRow)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = dp(14)

            container.addView(card, params)

            // Klik kartu untuk membuka detail tugas
            card.setOnClickListener {

                val intent = Intent(
                    this,
                    DetailTaskActivity::class.java
                )

                intent.putExtra("TASK_ID", task.id)
                startActivity(intent)
            }
        }
    }


    // ==============================
    // PENGINGAT DEADLINE
    // ==============================


    private fun showDeadlineReminder(
        container: LinearLayout,
        tasks: List<Task>
    ) {

        if (tasks.isEmpty()) return

        val nearestTask = tasks.minByOrNull {
            getDeadlineDays(it.deadline)
        } ?: return

        val daysLeft = getDeadlineDays(nearestTask.deadline)

        val reminderColor = when {
            daysLeft < 0L -> Color.parseColor("#FCE8E8")
            daysLeft <= 1L -> Color.parseColor("#FCE8E8")
            daysLeft <= 3L -> Color.parseColor("#FFF1DF")
            else -> Color.parseColor("#F1EBFA")
        }

        val accentColor = when {
            daysLeft < 0L -> Color.parseColor("#D9534F")
            daysLeft <= 1L -> Color.parseColor("#D9534F")
            daysLeft <= 3L -> Color.parseColor("#E89B35")
            else -> purple
        }

        val reminder = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = roundedBackground(reminderColor, 18)
        }

        val label = TextView(this).apply {
            text = when {
                daysLeft < 0L -> "DEADLINE TERLEWAT"
                daysLeft == 0L -> "DEADLINE HARI INI"
                daysLeft == 1L -> "DEADLINE BESOK"
                else -> "DEADLINE TERDEKAT"
            }

            textSize = 11f
            setTextColor(accentColor)
            setTypeface(null, Typeface.BOLD)
        }

        reminder.addView(label)

        val title = TextView(this).apply {
            text = nearestTask.title
            textSize = 16f
            setTextColor(darkPurple)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(7), 0, dp(5))
        }

        reminder.addView(title)

        val description = TextView(this).apply {
            text = when {
                daysLeft < 0L ->
                    "Terlambat ${-daysLeft} hari. Segera selesaikan tugasmu."

                daysLeft == 0L ->
                    "Tugas harus dikumpulkan hari ini."

                daysLeft == 1L ->
                    "Waktu tersisa 1 hari lagi."

                else ->
                    "Masih tersisa $daysLeft hari untuk mengerjakan tugas."
            }

            textSize = 13f
            setTextColor(gray)
        }

        reminder.addView(description)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.bottomMargin = dp(16)

        container.addView(reminder, 1, params)

        reminder.setOnClickListener {

            val intent = Intent(
                this,
                DetailTaskActivity::class.java
            )

            intent.putExtra("TASK_ID", nearestTask.id)
            startActivity(intent)
        }
    }


    // ==============================
    // HITUNG SISA HARI DEADLINE
    // ==============================

    private fun getDeadlineDays(deadline: String): Long {

        return try {

            val format = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            )

            format.isLenient = false

            val deadlineDate = format.parse(deadline)
                ?: return Long.MAX_VALUE

            val today = Calendar.getInstance()

            today.set(
                Calendar.HOUR_OF_DAY, 0
            )

            today.set(Calendar.MINUTE, 0)
            today.set(Calendar.SECOND, 0)
            today.set(Calendar.MILLISECOND, 0)

            val deadlineCalendar = Calendar.getInstance()

            deadlineCalendar.time = deadlineDate

            deadlineCalendar.set(
                Calendar.HOUR_OF_DAY, 0
            )

            deadlineCalendar.set(Calendar.MINUTE, 0)
            deadlineCalendar.set(Calendar.SECOND, 0)
            deadlineCalendar.set(Calendar.MILLISECOND, 0)

            TimeUnit.MILLISECONDS.toDays(
                deadlineCalendar.timeInMillis -
                        today.timeInMillis
            )

        } catch (e: Exception) {
            Long.MAX_VALUE
        }
    }

    private fun getDeadlineStatus(deadline: String): String {

        val days = getDeadlineDays(deadline)

        return when {
            days == Long.MAX_VALUE -> ""
            days < 0L -> "⚠️ Deadline sudah terlewat"
            days == 0L -> "🔴 Deadline hari ini"
            days == 1L -> "🔴 Deadline besok"
            days <= 3L -> "🟠 Deadline mendekat"
            else -> "📅 Masih $days hari lagi"
        }
    }


    private fun roundedBackground(
        color: Int,
        radius: Int
    ): android.graphics.drawable.GradientDrawable {

        return android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
