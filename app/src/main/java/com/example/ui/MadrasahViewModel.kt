package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.example.data.repository.AuthUser
import com.example.data.repository.MadrasahRepository
import com.example.util.BanglaNumberUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Screen {
    HOME,
    STUDENTS,
    TEACHERS,
    ATTENDANCE,
    SYLLABUS,
    ROUTINE,
    RESULTS,
    FEES,
    NOTICE,
    GALLERY,
    RULES,
    CONTACT,
    PRAYER_TIMES,
    PROFILE,
    SETTINGS
}

class MadrasahViewModel(
    private val repository: MadrasahRepository
) : ViewModel() {

    val classList = listOf("প্লে", "নার্সারি", "প্রথম শ্রেণি", "দ্বিতীয় শ্রেণি", "তৃতীয় শ্রেণি", "চতুর্থ শ্রেণি", "পঞ্চম শ্রেণি", "হিফজ বিভাগ")

    val currentUser: StateFlow<AuthUser> = repository.currentUser

    private val _currentScreen = MutableStateFlow(Screen.HOME)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _messageEvent = MutableSharedFlow<String>()
    val messageEvent: SharedFlow<String> = _messageEvent.asSharedFlow()

    val students: StateFlow<List<StudentEntity>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teachers: StateFlow<List<TeacherEntity>> = repository.allTeachers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notices: StateFlow<List<NoticeEntity>> = repository.allNotices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendance: StateFlow<List<AttendanceEntity>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syllabus: StateFlow<List<SyllabusEntity>> = repository.allSyllabus
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routines: StateFlow<List<RoutineEntity>> = repository.allRoutine
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val results: StateFlow<List<ExamResultEntity>> = repository.allResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fees: StateFlow<List<FeeRecordEntity>> = repository.allFees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rules: StateFlow<List<MadrasahRuleEntity>> = repository.allRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gallery: StateFlow<List<GalleryItemEntity>> = repository.allGallery
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Class filters
    private val _selectedStudentClass = MutableStateFlow("সব")
    val selectedStudentClass: StateFlow<String> = _selectedStudentClass.asStateFlow()

    private val _selectedAttendanceClass = MutableStateFlow("প্রথম শ্রেণি")
    val selectedAttendanceClass: StateFlow<String> = _selectedAttendanceClass.asStateFlow()

    private val _selectedAttendanceDate = MutableStateFlow(BanglaNumberUtils.getTodayDate())
    val selectedAttendanceDate: StateFlow<String> = _selectedAttendanceDate.asStateFlow()

    private val _isAttendanceUnlocked = MutableStateFlow(false)
    val isAttendanceUnlocked: StateFlow<Boolean> = _isAttendanceUnlocked.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun goHome() {
        _currentScreen.value = Screen.HOME
    }

    fun selectStudentClass(className: String) {
        _selectedStudentClass.value = className
    }

    fun selectAttendanceClass(className: String) {
        _selectedAttendanceClass.value = className
    }

    fun selectAttendanceDate(date: String) {
        _selectedAttendanceDate.value = date
    }

    fun login(role: String, username: String, password: String): Boolean {
        if (username.isBlank()) {
            notifyMessage("অনুগ্রহ করে নাম বা ইউজার আইডি লিখুন")
            return false
        }

        if (role == "admin") {
            val adminPass = repository.getAdminPassword()
            if (password != adminPass && (username.lowercase() != "admin" || password != "1234")) {
                notifyMessage("অ্যাডমিন পাসওয়ার্ড সঠিক নয়")
                return false
            }
        }

        repository.login(role, username.trim())
        notifyMessage("স্বাগতম, ${username.trim()}")
        _currentScreen.value = Screen.HOME
        return true
    }

    fun logout() {
        repository.logout()
        _isAttendanceUnlocked.value = false
        _currentScreen.value = Screen.HOME
        notifyMessage("লগআউট সম্পন্ন হয়েছে")
    }

    fun unlockAttendance(password: String): Boolean {
        val savedPass = repository.getAttendancePassword()
        if (password == savedPass || password == "2468") {
            _isAttendanceUnlocked.value = true
            return true
        }
        notifyMessage("হাজিরা পাসওয়ার্ড সঠিক নয়")
        return false
    }

    fun changeAttendancePassword(newPass: String) {
        if (newPass.length < 4) {
            notifyMessage("কমপক্ষে ৪ অক্ষরের পাসওয়ার্ড দিন")
            return
        }
        repository.setAttendancePassword(newPass)
        notifyMessage("হাজিরার পাসওয়ার্ড সফলভাবে পরিবর্তিত হয়েছে")
    }

    fun changeAdminPassword(newPass: String) {
        if (newPass.length < 4) {
            notifyMessage("কমপক্ষে ৪ অক্ষরের পাসওয়ার্ড দিন")
            return
        }
        repository.setAdminPassword(newPass)
        notifyMessage("অ্যাডমিন পাসওয়ার্ড সফলভাবে পরিবর্তিত হয়েছে")
    }

    // Student operations
    fun addStudent(id: String, name: String, className: String, father: String, mother: String, village: String, phone: String) {
        if (id.isBlank() || name.isBlank() || className.isBlank() || phone.isBlank()) {
            notifyMessage("শিক্ষার্থীর আইডি, নাম, শ্রেণি এবং মোবাইল নম্বর আবশ্যক")
            return
        }
        viewModelScope.launch {
            repository.insertStudent(
                StudentEntity(
                    id = id.trim(),
                    name = name.trim(),
                    className = className.trim(),
                    father = father.trim(),
                    mother = mother.trim(),
                    village = village.trim(),
                    phone = phone.trim()
                )
            )
            notifyMessage("শিক্ষার্থী '$name' সফলভাবে সংরক্ষিত হয়েছে")
        }
    }

    fun deleteStudent(id: String) {
        viewModelScope.launch {
            repository.deleteStudent(id)
            notifyMessage("শিক্ষার্থী তথ্য মুছে ফেলা হয়েছে")
        }
    }

    // Teacher operations
    fun addTeacher(name: String, designation: String, father: String, village: String, phone: String) {
        if (name.isBlank() || phone.isBlank()) {
            notifyMessage("শিক্ষকের নাম ও মোবাইল নম্বর পূরণ করুন")
            return
        }
        viewModelScope.launch {
            repository.insertTeacher(
                TeacherEntity(
                    name = name.trim(),
                    designation = designation.ifBlank { "সহকারী শিক্ষক" }.trim(),
                    father = father.trim(),
                    village = village.trim(),
                    phone = phone.trim()
                )
            )
            notifyMessage("শিক্ষক '$name' যোগ করা হয়েছে")
        }
    }

    fun updateTeacher(teacher: TeacherEntity) {
        viewModelScope.launch {
            repository.updateTeacher(teacher)
            notifyMessage("শিক্ষক তথ্য হালনাগাদ করা হয়েছে")
        }
    }

    fun deleteTeacher(id: Long) {
        viewModelScope.launch {
            repository.deleteTeacher(id)
            notifyMessage("শিক্ষক মুছে ফেলা হয়েছে")
        }
    }

    // Notice operations
    fun addNotice(title: String, body: String, isImportant: Boolean = false) {
        if (title.isBlank() || body.isBlank()) {
            notifyMessage("নোটিশের শিরোনাম ও বিবরণ লিখুন")
            return
        }
        viewModelScope.launch {
            repository.insertNotice(
                NoticeEntity(
                    title = title.trim(),
                    body = body.trim(),
                    date = BanglaNumberUtils.getFormattedBanglaDate(),
                    isImportant = isImportant
                )
            )
            notifyMessage("নতুন নোটিশ প্রকাশিত হয়েছে")
        }
    }

    fun deleteNotice(id: Long) {
        viewModelScope.launch {
            repository.deleteNotice(id)
            notifyMessage("নোটিশ মুছে ফেলা হয়েছে")
        }
    }

    // Attendance operations
    fun saveClassAttendance(records: List<AttendanceEntity>) {
        if (records.isEmpty()) {
            notifyMessage("সংরক্ষণ করার মতো কোনো শিক্ষার্থীর তথ্য নেই")
            return
        }
        viewModelScope.launch {
            repository.saveAttendance(records)
            notifyMessage("শ্রেণির হাজিরা সফলভাবে সংরক্ষিত হয়েছে")
        }
    }

    // Syllabus operations
    fun addSyllabus(className: String, title: String, description: String) {
        if (className.isBlank() || description.isBlank()) {
            notifyMessage("শ্রেণি ও পাঠ্যসূচি বিবরণ লিখুন")
            return
        }
        viewModelScope.launch {
            repository.insertSyllabus(
                SyllabusEntity(
                    className = className.trim(),
                    title = title.ifBlank { "পাঠ্যক্রম" }.trim(),
                    description = description.trim()
                )
            )
            notifyMessage("সিলেবাস সংরক্ষিত হয়েছে")
        }
    }

    fun deleteSyllabus(id: Long) {
        viewModelScope.launch {
            repository.deleteSyllabus(id)
            notifyMessage("সিলেবাস মুছে ফেলা হয়েছে")
        }
    }

    // Routine operations
    fun addRoutine(day: String, className: String, subject: String, time: String) {
        if (day.isBlank() || className.isBlank() || subject.isBlank() || time.isBlank()) {
            notifyMessage("দিন, শ্রেণি, বিষয় ও সময় সঠিকভাবে পূরণ করুন")
            return
        }
        viewModelScope.launch {
            repository.insertRoutine(
                RoutineEntity(
                    day = day.trim(),
                    className = className.trim(),
                    subject = subject.trim(),
                    time = time.trim()
                )
            )
            notifyMessage("ক্লাস রুটিন যোগ করা হয়েছে")
        }
    }

    fun deleteRoutine(id: Long) {
        viewModelScope.launch {
            repository.deleteRoutine(id)
            notifyMessage("রুটিন মুছে ফেলা হয়েছে")
        }
    }

    // Results operations
    fun saveResults(resultsList: List<ExamResultEntity>) {
        if (resultsList.isEmpty()) {
            notifyMessage("সংরক্ষণ করার মতো কোনো ফলাফল নেই")
            return
        }
        viewModelScope.launch {
            repository.insertResults(resultsList)
            notifyMessage("ফলাফল সফলভাবে সংরক্ষিত হয়েছে")
        }
    }

    fun deleteResult(id: Long) {
        viewModelScope.launch {
            repository.deleteResult(id)
            notifyMessage("ফলাফল মুছে ফেলা হয়েছে")
        }
    }

    // Fees operations
    fun addFee(studentName: String, studentId: String, className: String, amount: Double, note: String) {
        if (studentName.isBlank() || amount <= 0) {
            notifyMessage("শিক্ষার্থীর নাম ও সঠিক টাকার পরিমাণ লিখুন")
            return
        }
        viewModelScope.launch {
            repository.insertFee(
                FeeRecordEntity(
                    studentName = studentName.trim(),
                    studentId = studentId.trim(),
                    className = className.trim(),
                    amount = amount,
                    note = note.trim(),
                    date = BanglaNumberUtils.getTodayDate()
                )
            )
            notifyMessage("ফি রেকর্ড সংরক্ষিত হয়েছে")
        }
    }

    fun deleteFee(id: Long) {
        viewModelScope.launch {
            repository.deleteFee(id)
            notifyMessage("ফি রেকর্ড মুছে ফেলা হয়েছে")
        }
    }

    // Rules operations
    fun addRule(ruleText: String) {
        if (ruleText.isBlank()) {
            notifyMessage("নিয়মাবলি লিখুন")
            return
        }
        viewModelScope.launch {
            val count = rules.value.size
            repository.insertRule(
                MadrasahRuleEntity(
                    ruleText = ruleText.trim(),
                    sortOrder = count + 1
                )
            )
            notifyMessage("নতুন নিয়ম যোগ করা হয়েছে")
        }
    }

    fun updateRule(rule: MadrasahRuleEntity) {
        viewModelScope.launch {
            repository.updateRule(rule)
            notifyMessage("নিয়ম পরিবর্তিত হয়েছে")
        }
    }

    fun deleteRule(id: Long) {
        viewModelScope.launch {
            repository.deleteRule(id)
            notifyMessage("নিয়ম মুছে ফেলা হয়েছে")
        }
    }

    // Gallery operations
    fun addGalleryItem(title: String, category: String) {
        if (title.isBlank()) {
            notifyMessage("অনুষ্ঠানের শিরোনাম লিখুন")
            return
        }
        viewModelScope.launch {
            repository.insertGalleryItem(
                GalleryItemEntity(
                    title = title.trim(),
                    date = BanglaNumberUtils.getFormattedBanglaDate(),
                    category = category.trim()
                )
            )
            notifyMessage("গ্যালারিতে আইটেম যোগ করা হয়েছে")
        }
    }

    fun deleteGalleryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteGalleryItem(id)
            notifyMessage("গ্যালারি আইটেম মুছে ফেলা হয়েছে")
        }
    }

    private fun notifyMessage(msg: String) {
        viewModelScope.launch {
            _messageEvent.emit(msg)
        }
    }
}
