package com.example.mindtrackapp.model

data class Habit(
    val id: Long,
    val name: String,
    val targetPerWeek: Int,
    val completedDateKeys: Set<String> = emptySet()
) {
    fun isCompletedOn(dateKey: String): Boolean = completedDateKeys.contains(dateKey)


}
