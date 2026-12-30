package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.dao.MadrasahDao
import com.example.data.model.AttendanceEntity
import com.example.data.model.ExamResultEntity
import com.example.data.model.FeeRecordEntity
import com.example.data.model.GalleryItemEntity
import com.example.data.model.MadrasahRuleEntity
import com.example.data.model.NoticeEntity
import com.example.data.model.RoutineEntity
import com.example.data.model.StudentEntity
import com.example.data.model.SyllabusEntity
import com.example.data.model.TeacherEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUser(
    val role: String, // "admin" or "guardian"
    val name: String,
    val isLoggedIn: Boolean
)

class MadrasahRepository(
    private val dao: MadrasahDao,
    private val context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("noor_madina_prefs", Context.MODE_PRIVATE)

    private val _currentUser = MutableStateFlow(
        AuthUser(
            role = prefs.getString("user_role", "admin") ?: "admin",
            name = prefs.getString("user_name", "অ্যাডমিন") ?: "অ্যাডমিন",
            isLoggedIn = prefs.getBoolean("is_logged_in", true)
        )
    )
    val currentUser = _currentUser.asStateFlow()

    // Passwords
    fun getAdminPassword(): String = prefs.getString("admin_password", "1234") ?: "1234"
    fun setAdminPassword(password: String) {
        prefs.edit().putString("admin_password", password).apply()
    }

    fun getAttendancePassword(): String = prefs.getString("att_password", "2468") ?: "2468"
    fun setAttendancePassword(password: String) {
        prefs.edit().putString("att_password", password).apply()
    }

    // Login/Logout
    fun login(role: String, name: String) {
        prefs.edit()
            .putString("user_role", role)
            .putString("user_name", name)
            .putBoolean("is_logged_in", true)
            .apply()
        _currentUser.value = AuthUser(role = role, name = name, isLoggedIn = true)
    }

    fun logout() {
        prefs.edit()
            .putBoolean("is_logged_in", false)
            .apply()
        _currentUser.value = AuthUser(role = "guardian", name = "", isLoggedIn = false)
    }

    // Students
    val allStudents: Flow<List<StudentEntity>> = dao.getAllStudents()
    suspend fun insertStudent(student: StudentEntity) = dao.insertStudent(student)
    suspend fun deleteStudent(id: String) = dao.deleteStudentById(id)

    // Teachers
    val allTeachers: Flow<List<TeacherEntity>> = dao.getAllTeachers()
    suspend fun insertTeacher(teacher: TeacherEntity) = dao.insertTeacher(teacher)
    suspend fun updateTeacher(teacher: TeacherEntity) = dao.updateTeacher(teacher)
    suspend fun deleteTeacher(id: Long) = dao.deleteTeacherById(id)

    // Notices
    val allNotices: Flow<List<NoticeEntity>> = dao.getAllNotices()
    suspend fun insertNotice(notice: NoticeEntity) = dao.insertNotice(notice)
    suspend fun updateNotice(notice: NoticeEntity) = dao.updateNotice(notice)
    suspend fun deleteNotice(id: Long) = dao.deleteNoticeById(id)

    // Attendance
    val allAttendance: Flow<List<AttendanceEntity>> = dao.getAllAttendance()
    fun getAttendanceForDate(date: String): Flow<List<AttendanceEntity>> = dao.getAttendanceByDate(date)
    suspend fun saveAttendance(records: List<AttendanceEntity>) = dao.insertAttendanceList(records)

    // Syllabus
    val allSyllabus: Flow<List<SyllabusEntity>> = dao.getAllSyllabus()
    suspend fun insertSyllabus(syllabus: SyllabusEntity) = dao.insertSyllabus(syllabus)
    suspend fun deleteSyllabus(id: Long) = dao.deleteSyllabusById(id)

    // Routine
    val allRoutine: Flow<List<RoutineEntity>> = dao.getAllRoutine()
    suspend fun insertRoutine(routine: RoutineEntity) = dao.insertRoutine(routine)
    suspend fun deleteRoutine(id: Long) = dao.deleteRoutineById(id)

    // Results
    val allResults: Flow<List<ExamResultEntity>> = dao.getAllResults()
    suspend fun insertResult(result: ExamResultEntity) = dao.insertResult(result)
    suspend fun insertResults(results: List<ExamResultEntity>) = dao.insertResults(results)
    suspend fun deleteResult(id: Long) = dao.deleteResultById(id)

    // Fees
    val allFees: Flow<List<FeeRecordEntity>> = dao.getAllFees()
    suspend fun insertFee(fee: FeeRecordEntity) = dao.insertFee(fee)
    suspend fun deleteFee(id: Long) = dao.deleteFeeById(id)

    // Rules
    val allRules: Flow<List<MadrasahRuleEntity>> = dao.getAllRules()
    suspend fun insertRule(rule: MadrasahRuleEntity) = dao.insertRule(rule)
    suspend fun updateRule(rule: MadrasahRuleEntity) = dao.updateRule(rule)
    suspend fun deleteRule(id: Long) = dao.deleteRuleById(id)

    // Gallery
    val allGallery: Flow<List<GalleryItemEntity>> = dao.getAllGallery()
    suspend fun insertGalleryItem(item: GalleryItemEntity) = dao.insertGalleryItem(item)
    suspend fun deleteGalleryItem(id: Long) = dao.deleteGalleryItemById(id)
}
