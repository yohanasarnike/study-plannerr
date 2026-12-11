package com.example.studyplanner

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskActivity : AppCompatActivity() {

    private lateinit var database: DatabaseHelper
    private var taskId = -1
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        database = DatabaseHelper(this)

        val btnBack = findViewById<TextView>(R.id.btnBack)
        val txtHeaderTitle = findViewById<TextView>(R.id.txtHeaderTitle)
        val edtTitle = findViewById<EditText>(R.id.edtTitle)
        val edtCourse = findViewById<EditText>(R.id.edtCourse)
        val edtDeadline = findViewById<EditText>(R.id.edtDeadline)
        val edtDescription = findViewById<EditText>(R.id.edtDescription)
        val edtPriority = findViewById<EditText>(R.id.edtPriority)
        val btnSave = findViewById<Button>(R.id.btnSave)

        btnBack.setOnClickListener {
            finish()
        }

        taskId = intent.getIntExtra("TASK_ID", -1)

        if (taskId != -1) {
            txtHeaderTitle.text = "Edit Tugas"
            val task = database.getTask(taskId)
            if (task != null) {
                edtTitle.setText(task.title)
                edtCourse.setText(task.course)
                edtDeadline.setText(task.deadline)
                edtDescription.setText(task.description)
                edtPriority.setText(task.priority)
            }
        }

        edtDeadline.setOnClickListener {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                this,
                { _, selectedYear, selectedMonth, selectedDay ->
                    calendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val formattedDate = dateFormat.format(calendar.time)
                    edtDeadline.setText(formattedDate)

                    // Otomatis hitung prioritas berdasarkan tanggal deadline
                    val autoPriority = DatabaseHelper.calculatePriorityFromDeadline(formattedDate)
                    edtPriority.setText(autoPriority)
                },
                year,
                month,
                day
            )
            datePickerDialog.show()
        }

        btnSave.setOnClickListener {
            val title = edtTitle.text.toString().trim()
            val course = edtCourse.text.toString().trim()
            val deadline = edtDeadline.text.toString().trim()
            val description = edtDescription.text.toString().trim()
            var priority = edtPriority.text.toString().trim()

            if (priority.isEmpty() && deadline.isNotEmpty()) {
                priority = DatabaseHelper.calculatePriorityFromDeadline(deadline)
            }

            if (title.isEmpty() || course.isEmpty() || deadline.isEmpty()) {
                Toast.makeText(this, "Mohon lengkapi judul, mata kuliah, dan deadline!", Toast.LENGTH_SHORT).show()
            } else {
                if (taskId == -1) {
                    database.addTask(title, course, deadline, description, priority)
                    Toast.makeText(this, "Tugas berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                } else {
                    database.updateTask(taskId, title, course, deadline, description, priority)
                    Toast.makeText(this, "Tugas berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                }
                finish()
            }
        }
    }
}
