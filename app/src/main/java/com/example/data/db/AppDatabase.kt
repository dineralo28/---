package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        StudentEntity::class,
        TeacherEntity::class,
        NoticeEntity::class,
        AttendanceEntity::class,
        SyllabusEntity::class,
        RoutineEntity::class,
        ExamResultEntity::class,
        FeeRecordEntity::class,
        MadrasahRuleEntity::class,
        GalleryItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun madrasahDao(): MadrasahDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "noor_madina_db"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.madrasahDao())
                    }
                }
            }
        }

        suspend fun populateInitialData(dao: MadrasahDao) {
            // Seed Students
            val defaultStudents = listOf(
                StudentEntity("NM-001", "আব্দুল্লাহ আল মাহমুদ", "প্রথম শ্রেণি", "মাওলানা মোস্তাফিজুর রহমান", "আমিনা বেগম", "মাদ্রাসাপাড়া, সদর", "01711223344"),
                StudentEntity("NM-002", "মুহাম্মদ ওমর ফারুক", "প্রথম শ্রেণি", "আবু তাহের মিয়া", "ফাতেমা খাতুন", "ইসলামপুর, চন্দনপুর", "01819334455"),
                StudentEntity("NM-003", "ফাতিমা জান্নাত", "প্লে", "হাফেজ দেলোয়ার হোসেন", "রুমানা আক্তার", "শান্তিনগর", "01912445566"),
                StudentEntity("NM-004", "আব্দুর রহমান তাসিন", "নার্সারি", "সাইফুল ইসলাম", "নাছিমা আক্তার", "নূরজাহানপুর", "01723556677"),
                StudentEntity("NM-005", "ইমরান নাজির", "দ্বিতীয় শ্রেণি", "মুহাঃ নজরুল ইসলাম", "মরিয়ম বানু", "দক্ষিণপাড়া", "01614667788"),
                StudentEntity("NM-006", "হাসান মাহমুদ", "তৃতীয় শ্রেণি", "হারুনুর রশীদ", "শাহীনুর বেগম", "পূর্ব বাজার", "01515778899"),
                StudentEntity("NM-007", "আবু বকর সিদ্দীক", "চতুর্থ শ্রেণি", "মাওলানা জসিম উদ্দিন", "সালমা জান্নাত", "মিয়াপাড়া", "01716889900"),
                StudentEntity("NM-008", "মুহাম্মদ সালমান", "পঞ্চম শ্রেণি", "নূরুল ইসলাম", "খাদিজা বেগম", "উত্তরপাড়া", "01817990011")
            )
            dao.insertStudents(defaultStudents)

            // Seed Teachers
            val defaultTeachers = listOf(
                TeacherEntity(name = "মাওলানা মুফতি আহমাদুল্লাহ", designation = "মুহতামিম / প্রধান শিক্ষক", father = "আলহাজ্ব মাওলানা আব্দুল কাদের", village = "উমরাপাড়া, সদর", phone = "01710112233"),
                TeacherEntity(name = "হাফেজ ক্বারী নূরুল ইসলাম", designation = "হিফজ বিভাগীয় প্রধান", father = "মাওলানা শামসুল হক", village = "ইসলামপুর", phone = "01812223344"),
                TeacherEntity(name = "মাওলানা আবদুর রউফ", designation = "সহকারী শিক্ষক (কিতাব ও আরবি)", father = "আলহাজ্ব ফজলুর রহমান", village = "নূরনগর", phone = "01913334455"),
                TeacherEntity(name = "মাওলানা তারিক হাসান", designation = "শিক্ষক (বাংলা ও গণিত)", father = "মো. শফিকুল ইসলাম", village = "চকবাজার", phone = "01614445566")
            )
            dao.insertTeachers(defaultTeachers)

            // Seed Notices
            val defaultNotices = listOf(
                NoticeEntity(
                    title = "স্বাগতম - নূর-এ মদিনা মাদ্রাসা",
                    body = "নূর-এ মদিনা মাদ্রাসা ব্যবস্থাপনা মোবাইল অ্যাপ্লিকেশনে আপনাকে স্বাগতম। এই অ্যাপের মাধ্যমে অভিভাবক ও শিক্ষকগণ সকল তথ্য সহজে দেখতে ও পরিচালনা করতে পারবেন।",
                    date = "৩০ ডিসেম্বর ২০২৬",
                    isImportant = true
                ),
                NoticeEntity(
                    title = "নতুন শিক্ষাবর্ষে ভর্তি চলছে",
                    body = "প্লে থেকে ৫ম শ্রেণি ও হিফজুল কুরআন বিভাগে সীমিত আসনে নতুন শিক্ষার্থী ভর্তি চলছে। আগ্রহী অভিভাবকগণ মাদ্রাসা অফিসে দ্রুত যোগাযোগ করুন।",
                    date = "২৮ ডিসেম্বর ২০২৬",
                    isImportant = true
                ),
                NoticeEntity(
                    title = "মাসিক অভিভাবক সমাবেশ",
                    body = "আগামী শুক্রবার সকাল ১০ টায় মাদ্রাসা প্রাঙ্গণে সম্মানিত অভিভাবকবৃন্দের উপস্থিতিতে মাসিক মতবিনিময় সভা অনুষ্ঠিত হবে। সকলের উপস্থিতি একান্ত কাম্য।",
                    date = "২৫ ডিসেম্বর ২০২৬",
                    isImportant = false
                )
            )
            dao.insertNotices(defaultNotices)

            // Seed Rules
            val defaultRules = listOf(
                MadrasahRuleEntity(ruleText = "নিয়মিত ও সময়মতো মাদ্রাসায় উপস্থিত হতে হবে।", sortOrder = 1),
                MadrasahRuleEntity(ruleText = "শিক্ষক ও সহপাঠীদের সম্মান করতে হবে এবং ইসলামী সালাম প্রদান করতে হবে।", sortOrder = 2),
                MadrasahRuleEntity(ruleText = "পরিচ্ছন্নতা ও শৃঙ্খলা বজায় রাখতে হবে; নির্দিষ্ট মাদ্রাসার পোশাক পরিধান বাধ্যতামূলক।", sortOrder = 3),
                MadrasahRuleEntity(ruleText = "প্রতিষ্ঠানের যাবতীয় নিয়মকানুন ও সময়সূচি নিষ্ঠার সাথে মেনে চলতে হবে।", sortOrder = 4),
                MadrasahRuleEntity(ruleText = "অনুমতি ব্যতীত কোনো শিক্ষার্থী মাদ্রাসা প্রাঙ্গণ ত্যাগ করতে পারবে না।", sortOrder = 5),
                MadrasahRuleEntity(ruleText = "প্রতিটি ওয়াক্তের ফরজ নামাজ জামায়াতের সহিত আদায় করতে হবে।", sortOrder = 6)
            )
            dao.insertRules(defaultRules)

            // Seed Syllabus
            val defaultSyllabus = listOf(
                SyllabusEntity(className = "হিফজ বিভাগ", title = "হিফজুল কুরআন কারীম", description = "হিফজ সমাপন, তাজবীদ সহকারে বিশুদ্ধ তিলাওয়াত, দৈনন্দিন প্রয়োজনীয় মাসআলা-মাসায়েল ও দু'আ মুখস্থকরণ।"),
                SyllabusEntity(className = "প্লে", title = "প্রাথমিক পাঠ্যক্রম", description = "আরবি হরফ পরিচিতি, বাংলা বর্ণমালা ও সংখ্যা গণনা (১-২০), মৌলিক ইসলামী ছড়া ও শিষ্টাচার।"),
                SyllabusEntity(className = "নার্সারি", title = "কুরআন ও প্রাথমিক পাঠ", description = "কুরআন মাজিদের কায়দা তালীম, হরকত ও তানভীন, সহজ ইংরেজি শব্দ ও মৌলিক গণিত।"),
                SyllabusEntity(className = "প্রথম শ্রেণি", title = "নাজেরা ও পাঠ্যবই", description = "আমা পারা তিলাওয়াত, বাংলা সহজ পাঠ, প্রাথমিক গণিত, ইংরেজি রাইমস এবং ইসলামী তাহজীব-তমাদ্দুন।"),
                SyllabusEntity(className = "দ্বিতীয় শ্রেণি", title = "পূর্ণাঙ্গ তিলাওয়াত ও কিতাব", description = "কুরআন মাজিদ পূর্ণ তিলাওয়াত (১ম থেকে ১০ম পারা), ইসলামিয়াত, সহজ হিসাব ও বাংলা সাহিত্য।")
            )
            dao.insertSyllabusList(defaultSyllabus)

            // Seed Routine
            val defaultRoutines = listOf(
                RoutineEntity(day = "রবিবার", className = "প্রথম শ্রেণি", subject = "কুরআন কারীম ও কায়দা", time = "সকাল ০৮:০০ - ০৯:০০"),
                RoutineEntity(day = "রবিবার", className = "প্রথম শ্রেণি", subject = "বাংলা ও হাতের লেখা", time = "সকাল ০৯:০০ - ১০:০০"),
                RoutineEntity(day = "রবিবার", className = "প্রথম শ্রেণি", subject = "প্রাথমিক গণিত", time = "সকাল ১০:১৫ - ১১:১৫"),
                RoutineEntity(day = "রবিবার", className = "প্রথম শ্রেণি", subject = "ইসলামিয়াত ও দু'আ", time = "সকাল ১১:১৫ - ১২:০০"),
                RoutineEntity(day = "সোমবার", className = "হিফজ বিভাগ", subject = "নতুন ছবক তিলাওয়াত", time = "সকাল ০৭:৩০ - ০৯:৩০"),
                RoutineEntity(day = "সোমবার", className = "হিফজ বিভাগ", subject = "পেছনের পারা আমুখতা", time = "সকাল ০৯:৪৫ - ১১:৪৫")
            )
            dao.insertRoutines(defaultRoutines)

            // Seed Fees
            val defaultFees = listOf(
                FeeRecordEntity(studentName = "আব্দুল্লাহ আল মাহমুদ", studentId = "NM-001", className = "প্রথম শ্রেণি", amount = 1500.0, note = "মাসিক বেতন ও টিফিন ফি (ডিসেম্বর)", date = "২০২৬-১২-২৮"),
                FeeRecordEntity(studentName = "মুহাম্মদ ওমর ফারুক", studentId = "NM-002", className = "প্রথম শ্রেণি", amount = 1500.0, note = "মাসিক বেতন (ডিসেম্বর)", date = "২০২৬-১২-২৭"),
                FeeRecordEntity(studentName = "ফাতিমা জান্নাত", studentId = "NM-003", className = "প্লে", amount = 1200.0, note = "ভর্তি ফরম ও সেশন চার্জ", date = "২০২৬-১২-২৫")
            )
            dao.insertFees(defaultFees)

            // Seed Results
            val defaultResults = listOf(
                ExamResultEntity(studentId = "NM-001", studentName = "আব্দুল্লাহ আল মাহমুদ", className = "প্রথম শ্রেণি", examName = "বার্ষিক পরীক্ষা", subject = "কুরআন তিলাওয়াত ও তাজবীদ", mark = 95.0, totalMark = 100.0),
                ExamResultEntity(studentId = "NM-001", studentName = "আব্দুল্লাহ আল মাহমুদ", className = "প্রথম শ্রেণি", examName = "বার্ষিক পরীক্ষা", subject = "ইসলামিয়াত ও দু'আ", mark = 92.0, totalMark = 100.0),
                ExamResultEntity(studentId = "NM-001", studentName = "আব্দুল্লাহ আল মাহমুদ", className = "প্রথম শ্রেণি", examName = "বার্ষিক পরীক্ষা", subject = "বাংলা ও গণিত", mark = 88.0, totalMark = 100.0),
                ExamResultEntity(studentId = "NM-002", studentName = "মুহাম্মদ ওমর ফারুক", className = "প্রথম শ্রেণি", examName = "বার্ষিক পরীক্ষা", subject = "কুরআন তিলাওয়াত ও তাজবীদ", mark = 90.0, totalMark = 100.0),
                ExamResultEntity(studentId = "NM-002", studentName = "মুহাম্মদ ওমর ফারুক", className = "প্রথম শ্রেণি", examName = "বার্ষিক পরীক্ষা", subject = "ইসলামিয়াত ও দু'আ", mark = 89.0, totalMark = 100.0),
                ExamResultEntity(studentId = "NM-002", studentName = "মুহাম্মদ ওমর ফারুক", className = "প্রথম শ্রেণি", examName = "বার্ষিক পরীক্ষা", subject = "বাংলা ও গণিত", mark = 85.0, totalMark = 100.0)
            )
            dao.insertResults(defaultResults)

            // Seed Gallery
            val defaultGallery = listOf(
                GalleryItemEntity(title = "বার্ষিক হিফজ সমাপনী ও পাগড়ী প্রদান অনুষ্ঠান", date = "২০২৬-১২-১৫", category = "দস্তারবন্দী"),
                GalleryItemEntity(title = "হিফজুল কুরআন ও ক্বিরাআত প্রতিযোগিতা", date = "২০২৬-১১-২০", category = "পুরস্কার বিতরণ"),
                GalleryItemEntity(title = "নতুন শিক্ষাবর্ষের সবক উদ্বোধন ও দু'আ মাহফিল", date = "২০২৬-১০-০৫", category = "মাহফিল")
            )
            dao.insertGalleryItems(defaultGallery)
        }
    }
}
