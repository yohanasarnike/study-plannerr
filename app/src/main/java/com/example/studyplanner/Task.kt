package com.example.studyplanner

data class Task(
    val id: Int,
    val title: String,
    val course: String,
    val deadline: String,
    val description: String,
    val priority: String,
    val isDone: Boolean
)
