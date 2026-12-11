package com.example.studyplanner

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "StudyPlanner.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTasksTable = """
            CREATE TABLE tasks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT,
                course TEXT,
                deadline TEXT,
                description TEXT,
                priority TEXT,
                isDone INTEGER DEFAULT 0
            )
        """.trimIndent()

        val createSchedulesTable = """
            CREATE TABLE schedules (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                day TEXT,
                course TEXT,
                time TEXT,
                room TEXT
            )
        """.trimIndent()

        db.execSQL(createTasksTable)
        db.execSQL(createSchedulesTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS tasks")
        db.execSQL("DROP TABLE IF EXISTS schedules")
        onCreate(db)
    }

    // --- TASK OPERATIONS ---

    fun addTask(
        title: String,
        course: String,
        deadline: String,
        description: String,
        priority: String
    ): Long {
        val db = writableDatabase
        val values = ContentValues()

        values.put("title", title)
        values.put("course", course)
        values.put("deadline", deadline)
        values.put("description", description)
        values.put("priority", priority)
        values.put("isDone", 0)

        return db.insert("tasks", null, values)
    }

    fun getAllTasks(): ArrayList<Task> {
        val taskList = ArrayList<Task>()
        val db = readableDatabase

        // Order tasks so unfinished tasks with nearest deadlines appear first
        val cursor = db.rawQuery(
            "SELECT * FROM tasks ORDER BY isDone ASC, deadline ASC, id DESC",
            null
        )

        if (cursor.moveToFirst()) {
            val idIdx = cursor.getColumnIndex("id")
            val titleIdx = cursor.getColumnIndex("title")
            val courseIdx = cursor.getColumnIndex("course")
            val deadlineIdx = cursor.getColumnIndex("deadline")
            val descriptionIdx = cursor.getColumnIndex("description")
            val priorityIdx = cursor.getColumnIndex("priority")
            val isDoneIdx = cursor.getColumnIndex("isDone")

            do {
                val task = Task(
                    id = if (idIdx != -1) cursor.getInt(idIdx) else 0,
                    title = if (titleIdx != -1) cursor.getString(titleIdx) ?: "" else "",
                    course = if (courseIdx != -1) cursor.getString(courseIdx) ?: "" else "",
                    deadline = if (deadlineIdx != -1) cursor.getString(deadlineIdx) ?: "" else "",
                    description = if (descriptionIdx != -1) cursor.getString(descriptionIdx) ?: "" else "",
                    priority = if (priorityIdx != -1) cursor.getString(priorityIdx) ?: "" else "",
                    isDone = if (isDoneIdx != -1) cursor.getInt(isDoneIdx) == 1 else false
                )

                taskList.add(task)

            } while (cursor.moveToNext())
        }

        cursor.close()
        return taskList
    }

    fun getTask(id: Int): Task? {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM tasks WHERE id = ?",
            arrayOf(id.toString())
        )

        var task: Task? = null

        if (cursor.moveToFirst()) {
            val idIdx = cursor.getColumnIndex("id")
            val titleIdx = cursor.getColumnIndex("title")
            val courseIdx = cursor.getColumnIndex("course")
            val deadlineIdx = cursor.getColumnIndex("deadline")
            val descriptionIdx = cursor.getColumnIndex("description")
            val priorityIdx = cursor.getColumnIndex("priority")
            val isDoneIdx = cursor.getColumnIndex("isDone")

            task = Task(
                id = if (idIdx != -1) cursor.getInt(idIdx) else 0,
                title = if (titleIdx != -1) cursor.getString(titleIdx) ?: "" else "",
                course = if (courseIdx != -1) cursor.getString(courseIdx) ?: "" else "",
                deadline = if (deadlineIdx != -1) cursor.getString(deadlineIdx) ?: "" else "",
                description = if (descriptionIdx != -1) cursor.getString(descriptionIdx) ?: "" else "",
                priority = if (priorityIdx != -1) cursor.getString(priorityIdx) ?: "" else "",
                isDone = if (isDoneIdx != -1) cursor.getInt(isDoneIdx) == 1 else false
            )
        }

        cursor.close()
        return task
    }

    fun updateTask(
        id: Int,
        title: String,
        course: String,
        deadline: String,
        description: String,
        priority: String
    ): Int {
        val values = ContentValues()

        values.put("title", title)
        values.put("course", course)
        values.put("deadline", deadline)
        values.put("description", description)
        values.put("priority", priority)

        return writableDatabase.update(
            "tasks",
            values,
            "id = ?",
            arrayOf(id.toString())
        )
    }

    fun deleteTask(id: Int): Int {
        return writableDatabase.delete(
            "tasks",
            "id = ?",
            arrayOf(id.toString())
        )
    }

    fun markDone(id: Int): Int {
        val values = ContentValues()
        values.put("isDone", 1)

        return writableDatabase.update(
            "tasks",
            values,
            "id = ?",
            arrayOf(id.toString())
        )
    }

    // --- SCHEDULE OPERATIONS ---

    fun addSchedule(
        day: String,
        course: String,
        time: String,
        room: String
    ): Long {
        val db = writableDatabase
        val values = ContentValues()

        values.put("day", day)
        values.put("course", course)
        values.put("time", time)
        values.put("room", room)

        return db.insert("schedules", null, values)
    }

    fun getAllSchedules(): ArrayList<Schedule> {
        val scheduleList = ArrayList<Schedule>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM schedules ORDER BY id DESC",
            null
        )

        if (cursor.moveToFirst()) {
            val idIdx = cursor.getColumnIndex("id")
            val dayIdx = cursor.getColumnIndex("day")
            val courseIdx = cursor.getColumnIndex("course")
            val timeIdx = cursor.getColumnIndex("time")
            val roomIdx = cursor.getColumnIndex("room")

            do {
                val schedule = Schedule(
                    id = if (idIdx != -1) cursor.getInt(idIdx) else 0,
                    day = if (dayIdx != -1) cursor.getString(dayIdx) ?: "" else "",
                    course = if (courseIdx != -1) cursor.getString(courseIdx) ?: "" else "",
                    time = if (timeIdx != -1) cursor.getString(timeIdx) ?: "" else "",
                    room = if (roomIdx != -1) cursor.getString(roomIdx) ?: "" else ""
                )
                scheduleList.add(schedule)
            } while (cursor.moveToNext())
        }

        cursor.close()
        return scheduleList
    }

    fun getTodaySchedules(dayName: String): ArrayList<Schedule> {
        val scheduleList = ArrayList<Schedule>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM schedules WHERE LOWER(day) = LOWER(?) ORDER BY time ASC",
            arrayOf(dayName)
        )

        if (cursor.moveToFirst()) {
            val idIdx = cursor.getColumnIndex("id")
            val dayIdx = cursor.getColumnIndex("day")
            val courseIdx = cursor.getColumnIndex("course")
            val timeIdx = cursor.getColumnIndex("time")
            val roomIdx = cursor.getColumnIndex("room")

            do {
                val schedule = Schedule(
                    id = if (idIdx != -1) cursor.getInt(idIdx) else 0,
                    day = if (dayIdx != -1) cursor.getString(dayIdx) ?: "" else "",
                    course = if (courseIdx != -1) cursor.getString(courseIdx) ?: "" else "",
                    time = if (timeIdx != -1) cursor.getString(timeIdx) ?: "" else "",
                    room = if (roomIdx != -1) cursor.getString(roomIdx) ?: "" else ""
                )
                scheduleList.add(schedule)
            } while (cursor.moveToNext())
        }

        cursor.close()
        return scheduleList
    }

    fun deleteSchedule(id: Int): Int {
        return writableDatabase.delete(
            "schedules",
            "id = ?",
            arrayOf(id.toString())
        )
    }

    fun updateSchedule(
        id: Int,
        day: String,
        course: String,
        time: String,
        room: String
    ): Int {

        val values = ContentValues()

        values.put("day", day)
        values.put("course", course)
        values.put("time", time)
        values.put("room", room)

        return writableDatabase.update(
            "schedules",
            values,
            "id = ?",
            arrayOf(id.toString())
        )
    }


    companion object {
        /**
         * Calculates priority automatically based on deadline date proximity.
         * The closer the deadline, the higher the priority.
         */
        fun calculatePriorityFromDeadline(deadlineStr: String): String {
            if (deadlineStr.isBlank()) return "Sedang 🟡"

            val formats = arrayOf(
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()),
                SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()),
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()),
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            )

            var deadlineDate: Date? = null
            for (format in formats) {
                try {
                    deadlineDate = format.parse(deadlineStr)
                    if (deadlineDate != null) break
                } catch (e: Exception) {
                    // Try next format
                }
            }

            if (deadlineDate == null) {
                return "Sedang 🟡"
            }

            val today = Calendar.getInstance()
            today.set(Calendar.HOUR_OF_DAY, 0)
            today.set(Calendar.MINUTE, 0)
            today.set(Calendar.SECOND, 0)
            today.set(Calendar.MILLISECOND, 0)

            val deadlineCal = Calendar.getInstance()
            deadlineCal.time = deadlineDate
            deadlineCal.set(Calendar.HOUR_OF_DAY, 0)
            deadlineCal.set(Calendar.MINUTE, 0)
            deadlineCal.set(Calendar.SECOND, 0)
            deadlineCal.set(Calendar.MILLISECOND, 0)

            val diffMillis = deadlineCal.timeInMillis - today.timeInMillis
            val diffDays = (diffMillis / (1000 * 60 * 60 * 24)).toInt()

            return when {
                diffDays < 0 -> "Terlewat ⚠️"
                diffDays <= 1 -> "Sangat Tinggi 🔴" // Deadline hari ini atau besok
                diffDays <= 3 -> "Tinggi 🟠"        // Deadline 2-3 hari lagi
                diffDays <= 7 -> "Sedang 🟡"        // Deadline 4-7 hari lagi
                else -> "Rendah 🟢"                 // > 7 hari
            }
        }
    }
}
