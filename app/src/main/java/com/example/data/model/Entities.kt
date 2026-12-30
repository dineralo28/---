package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String, // e.g. "NM-001"
    val name: String,
    val className: String, // e.g. "প্লে", "নার্সারি", "প্রথম শ্রেণি", etc.
    val father: String,
    val mother: String,
    val village: String,
    val phone: String
)

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val designation: String = "শিক্ষক",
    val father: String,
    val village: String,
    val phone: String
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val date: String,
    val isImportant: Boolean = false
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: String,
    val studentName: String,
    val className: String,
    val date: String, // YYYY-MM-DD
    val status: String // "উপস্থিত", "অনুপস্থিত", "ছুটি"
)

@Entity(tableName = "syllabus")
data class SyllabusEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val className: String,
    val title: String,
    val description: String
)

@Entity(tableName = "routine")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val day: String,
    val className: String,
    val subject: String,
    val time: String
)

@Entity(tableName = "results")
data class ExamResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: String,
    val studentName: String,
    val className: String,
    val examName: String,
    val subject: String,
    val mark: Double,
    val totalMark: Double
)

@Entity(tableName = "fees")
data class FeeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentName: String,
    val studentId: String = "",
    val className: String = "",
    val amount: Double,
    val note: String,
    val date: String
)

@Entity(tableName = "rules")
data class MadrasahRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ruleText: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "gallery")
data class GalleryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val date: String,
    val category: String = "অনুষ্ঠান"
)
