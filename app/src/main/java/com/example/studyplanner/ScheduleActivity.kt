
package com.example.studyplanner


import android.view.View
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ScheduleActivity : AppCompatActivity() {

    private lateinit var database: DatabaseHelper

    private val daysList = arrayOf(
        "Senin", "Selasa", "Rabu",
        "Kamis", "Jumat", "Sabtu", "Minggu"
    )

    private val purple = Color.parseColor("#7651AE")
    private val darkPurple = Color.parseColor("#29213D")
    private val gray = Color.parseColor("#777777")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule)
        val formAddSchedule = findViewById<LinearLayout>(R.id.formAddSchedule)
        val btnToggleAddSchedule = findViewById<Button>(R.id.btnToggleAddSchedule)

        formAddSchedule.visibility = View.GONE

        btnToggleAddSchedule.setOnClickListener {
            if (formAddSchedule.visibility == View.GONE) {
                formAddSchedule.visibility = View.VISIBLE
                btnToggleAddSchedule.text = "− Tutup Formulir"
            } else {
                formAddSchedule.visibility = View.GONE
                btnToggleAddSchedule.text = "+ Tambah Jadwal Kuliah"
            }
        }

        database = DatabaseHelper(this)

        val btnBack = findViewById<TextView>(R.id.btnBack)
        val spnDay = findViewById<Spinner>(R.id.spnDay)
        val edtCourse = findViewById<EditText>(R.id.edtScheduleCourse)
        val edtTime = findViewById<EditText>(R.id.edtScheduleTime)
        val edtRoom = findViewById<EditText>(R.id.edtScheduleRoom)
        val btnAddSchedule = findViewById<Button>(R.id.btnAddSchedule)

        btnBack.setOnClickListener {
            finish()
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            daysList
        )

        spnDay.adapter = adapter

        btnAddSchedule.setOnClickListener {

            val day = spnDay.selectedItem.toString()
            val course = edtCourse.text.toString().trim()
            val time = edtTime.text.toString().trim()
            val room = edtRoom.text.toString().trim()

            if (course.isEmpty() || time.isEmpty() || room.isEmpty()) {

                Toast.makeText(
                    this,
                    "Harap lengkapi semua data jadwal!",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                database.addSchedule(day, course, time, room)

                Toast.makeText(
                    this,
                    "Jadwal berhasil ditambahkan!",
                    Toast.LENGTH_SHORT
                ).show()

                edtCourse.setText("")
                edtTime.setText("")
                edtRoom.setText("")

                loadSchedules()
            }
        }

        loadSchedules()
    }

    // =========================
    // MENAMPILKAN JADWAL
    // =========================

    private fun loadSchedules() {

        val container =
            findViewById<LinearLayout>(R.id.scheduleContainer)

        container.removeAllViews()

        val schedules = database.getAllSchedules()

        if (schedules.isEmpty()) {

            val emptyText = TextView(this)

            emptyText.text =
                "Belum ada jadwal kuliah.\nYuk, tambahkan jadwalmu! 📚"

            emptyText.textSize = 15f
            emptyText.setTextColor(gray)
            emptyText.gravity = Gravity.CENTER

            emptyText.setPadding(
                dp(20), dp(30), dp(20), dp(30)
            )

            container.addView(emptyText)

            return
        }

        for (schedule in schedules) {

            val itemLayout = LinearLayout(this)

            itemLayout.orientation = LinearLayout.VERTICAL

            itemLayout.setBackgroundResource(
                R.drawable.bg_task_item
            )

            itemLayout.setPadding(
                dp(16), dp(16), dp(16), dp(16)
            )

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = dp(14)

            itemLayout.layoutParams = params

            // Nama mata kuliah
            val txtCourse = TextView(this)

            txtCourse.text = "📚 ${schedule.course}"
            txtCourse.textSize = 17f
            txtCourse.setTextColor(darkPurple)
            txtCourse.setTypeface(null, Typeface.BOLD)

            // Hari
            val txtDay = TextView(this)

            txtDay.text = "🗓️ ${schedule.day}"
            txtDay.textSize = 14f
            txtDay.setTextColor(purple)

            // Jam dan ruangan
            val txtDetails = TextView(this)

            txtDetails.text =
                "⏰ ${schedule.time}     🏫 ${schedule.room}"

            txtDetails.textSize = 14f
            txtDetails.setTextColor(gray)

            txtDetails.setPadding(
                0, dp(8), 0, dp(12)
            )

            // Baris tombol
            val buttonLayout = LinearLayout(this)

            buttonLayout.orientation =
                LinearLayout.HORIZONTAL

            buttonLayout.gravity = Gravity.END

            // Tombol Edit
            val btnEdit = Button(this)

            btnEdit.text = "Edit"
            btnEdit.textSize = 12f
            btnEdit.setTextColor(Color.WHITE)
            btnEdit.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(purple)
            )

            // Tombol Hapus
            val btnDelete = Button(this)

            btnDelete.text = "Hapus"
            btnDelete.textSize = 12f
            btnDelete.setTextColor(Color.WHITE)

            btnDelete.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                    Color.parseColor("#D76B78")
                )
            )

            val buttonParams = LinearLayout.LayoutParams(
                0,
                dp(45),
                1f
            )

            buttonParams.marginStart = dp(5)
            buttonParams.marginEnd = dp(5)

            buttonLayout.addView(btnEdit, buttonParams)
            buttonLayout.addView(btnDelete, buttonParams)

            // Aksi Edit
            btnEdit.setOnClickListener {
                showEditDialog(schedule.id)
            }

            // Aksi Hapus
            btnDelete.setOnClickListener {

                AlertDialog.Builder(this)
                    .setTitle("Hapus Jadwal")
                    .setMessage(
                        "Apakah kamu yakin ingin menghapus jadwal ${schedule.course}?"
                    )
                    .setPositiveButton("Hapus") { _, _ ->

                        database.deleteSchedule(schedule.id)

                        Toast.makeText(
                            this,
                            "Jadwal berhasil dihapus!",
                            Toast.LENGTH_SHORT
                        ).show()

                        loadSchedules()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }

            itemLayout.addView(txtCourse)
            itemLayout.addView(txtDay)
            itemLayout.addView(txtDetails)
            itemLayout.addView(buttonLayout)

            container.addView(itemLayout)
        }
    }

    // =========================
    // FORM EDIT JADWAL
    // =========================

    private fun showEditDialog(scheduleId: Int) {

        val schedule = database.getAllSchedules()
            .find { it.id == scheduleId } ?: return

        val formLayout = LinearLayout(this)

        formLayout.orientation = LinearLayout.VERTICAL

        formLayout.setPadding(
            dp(24), dp(12), dp(24), dp(8)
        )

        val txtDay = TextView(this)
        txtDay.text = "Hari Kuliah"
        txtDay.textSize = 14f
        txtDay.setTextColor(darkPurple)

        val spnDay = Spinner(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            daysList
        )

        spnDay.adapter = adapter

        val dayPosition = daysList.indexOf(schedule.day)

        if (dayPosition >= 0) {
            spnDay.setSelection(dayPosition)
        }

        val edtCourse = EditText(this)
        edtCourse.hint = "Nama Mata Kuliah"
        edtCourse.setText(schedule.course)

        val edtTime = EditText(this)
        edtTime.hint = "Jam Kuliah"
        edtTime.setText(schedule.time)

        val edtRoom = EditText(this)
        edtRoom.hint = "Ruangan"
        edtRoom.setText(schedule.room)

        formLayout.addView(txtDay)
        formLayout.addView(spnDay)
        formLayout.addView(edtCourse)
        formLayout.addView(edtTime)
        formLayout.addView(edtRoom)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Jadwal Kuliah")
            .setView(formLayout)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val day = spnDay.selectedItem.toString()
                val course = edtCourse.text.toString().trim()
                val time = edtTime.text.toString().trim()
                val room = edtRoom.text.toString().trim()

                if (
                    course.isEmpty() ||
                    time.isEmpty() ||
                    room.isEmpty()
                ) {

                    Toast.makeText(
                        this,
                        "Semua data harus diisi!",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                val result = database.updateSchedule(
                    scheduleId,
                    day,
                    course,
                    time,
                    room
                )

                if (result > 0) {

                    Toast.makeText(
                        this,
                        "Jadwal berhasil diperbarui!",
                        Toast.LENGTH_SHORT
                    ).show()

                    dialog.dismiss()
                    loadSchedules()

                } else {

                    Toast.makeText(
                        this,
                        "Gagal memperbarui jadwal!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        dialog.show()
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}
