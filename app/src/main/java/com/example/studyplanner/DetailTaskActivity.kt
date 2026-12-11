package com.example.studyplanner

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog

class DetailTaskActivity : AppCompatActivity() {

    private lateinit var database: DatabaseHelper
    private var taskId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_task)

        database = DatabaseHelper(this)

        taskId = intent.getIntExtra("TASK_ID", -1)

        val btnBack = findViewById<TextView>(R.id.btnBack)
        val btnEdit = findViewById<Button>(R.id.btnEdit)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val btnDone = findViewById<Button>(R.id.btnDone)

        btnBack.setOnClickListener {
            finish()
        }

        btnEdit.setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java)
            intent.putExtra("TASK_ID", taskId)
            startActivity(intent)
        }

        btnDelete.setOnClickListener {

            AlertDialog.Builder(this)
                .setTitle("Hapus Tugas")
                .setMessage("Apakah kamu yakin ingin menghapus tugas ini?")
                .setPositiveButton("Hapus") { _, _ ->

                    database.deleteTask(taskId)

                    Toast.makeText(
                        this,
                        "Tugas berhasil dihapus!",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        btnDone.setOnClickListener {
            database.markDone(taskId)
            Toast.makeText(this, "Tugas berhasil ditandai selesai!", Toast.LENGTH_SHORT).show()
            showTask()
        }
    }

    override fun onResume() {
        super.onResume()
        showTask()
    }

    private fun showTask() {
        val task = database.getTask(taskId) ?: return

        findViewById<TextView>(R.id.txtDetailTitle).text = task.title

        findViewById<TextView>(R.id.txtDetailCourse).text = "Mata Kuliah: ${task.course}"

        findViewById<TextView>(R.id.txtDetailDeadline).text = "Deadline: ${task.deadline}"

        findViewById<TextView>(R.id.txtDetailDescription).text =
            if (task.description.isNotEmpty()) "Deskripsi: ${task.description}" else "Deskripsi: (Tidak ada deskripsi)"

        val priorityText = if (task.priority.isNotEmpty()) {
            task.priority
        } else {
            DatabaseHelper.calculatePriorityFromDeadline(task.deadline)
        }
        findViewById<TextView>(R.id.txtDetailPriority).text = "Prioritas: $priorityText"

        findViewById<TextView>(R.id.txtDetailStatus).text =
            if (task.isDone) "Status: ✓ Selesai" else "Status: ⏳ Belum selesai"

        val btnDone = findViewById<Button>(R.id.btnDone)
        btnDone.isEnabled = !task.isDone
        if (task.isDone) {
            btnDone.text = "Tugas Sudah Selesai"
        } else {
            btnDone.text = "Tandai Selesai"
        }
    }
}
