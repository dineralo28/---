package com.example.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.MadrasahHeader
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.FeesScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoticeScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.RoutineScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.screens.TeachersScreen
import com.example.ui.theme.BorderLine
import com.example.ui.theme.GreenPillBg
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.IslamicGreenDark
import com.example.ui.theme.TextInk
import com.example.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MadrasahApp(viewModel: MadrasahViewModel) {
    val context = LocalContext.current
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val authUser by viewModel.currentUser.collectAsStateWithLifecycle()

    val students by viewModel.students.collectAsStateWithLifecycle()
    val teachers by viewModel.teachers.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val attendance by viewModel.attendance.collectAsStateWithLifecycle()
    val syllabus by viewModel.syllabus.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val fees by viewModel.fees.collectAsStateWithLifecycle()
    val rules by viewModel.rules.collectAsStateWithLifecycle()
    val gallery by viewModel.gallery.collectAsStateWithLifecycle()

    val selectedStudentClass by viewModel.selectedStudentClass.collectAsStateWithLifecycle()
    val selectedAttendanceClass by viewModel.selectedAttendanceClass.collectAsStateWithLifecycle()
    val selectedAttendanceDate by viewModel.selectedAttendanceDate.collectAsStateWithLifecycle()
    val isAttendanceUnlocked by viewModel.isAttendanceUnlocked.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.messageEvent) {
        viewModel.messageEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Network connectivity check
    var isOnline by remember { mutableStateOf(isNetworkAvailable(context)) }

    // Handle system back navigation
    if (currentScreen != Screen.HOME) {
        BackHandler {
            viewModel.goHome()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (currentScreen == Screen.HOME) {
                MadrasahHeader(isOnline = isOnline)
            } else {
                SubScreenTopBar(
                    title = getScreenTitle(currentScreen),
                    onBackClick = { viewModel.goHome() }
                )
            }
        },
        bottomBar = {
            MadrasahBottomBar(
                currentScreen = currentScreen,
                onNavigate = { screen -> viewModel.navigateTo(screen) }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                Screen.HOME -> HomeScreen(
                    authUser = authUser,
                    studentCount = students.size,
                    teacherCount = teachers.size,
                    attendanceCount = attendance.count { it.date == selectedAttendanceDate },
                    notices = notices,
                    onNavigate = { viewModel.navigateTo(it) },
                    onLogout = { viewModel.logout() }
                )

                Screen.STUDENTS -> StudentsScreen(
                    students = students,
                    classList = viewModel.classList,
                    selectedClass = selectedStudentClass,
                    authUser = authUser,
                    onClassSelected = { viewModel.selectStudentClass(it) },
                    onAddStudent = { id, name, cls, f, m, v, p -> viewModel.addStudent(id, name, cls, f, m, v, p) },
                    onDeleteStudent = { viewModel.deleteStudent(it) }
                )

                Screen.TEACHERS -> TeachersScreen(
                    teachers = teachers,
                    authUser = authUser,
                    onAddTeacher = { n, d, f, v, p -> viewModel.addTeacher(n, d, f, v, p) },
                    onUpdateTeacher = { viewModel.updateTeacher(it) },
                    onDeleteTeacher = { viewModel.deleteTeacher(it) }
                )

                Screen.ATTENDANCE -> AttendanceScreen(
                    students = students,
                    attendanceRecords = attendance,
                    classList = viewModel.classList,
                    selectedClass = selectedAttendanceClass,
                    selectedDate = selectedAttendanceDate,
                    isUnlocked = isAttendanceUnlocked,
                    authUser = authUser,
                    onClassSelected = { viewModel.selectAttendanceClass(it) },
                    onDateSelected = { viewModel.selectAttendanceDate(it) },
                    onUnlock = { viewModel.unlockAttendance(it) },
                    onSaveAttendance = { viewModel.saveClassAttendance(it) },
                    onChangeAttendancePassword = { viewModel.changeAttendancePassword(it) }
                )

                Screen.SYLLABUS -> SyllabusScreen(
                    syllabusList = syllabus,
                    classList = viewModel.classList,
                    authUser = authUser,
                    onAddSyllabus = { c, t, d -> viewModel.addSyllabus(c, t, d) },
                    onDeleteSyllabus = { viewModel.deleteSyllabus(it) }
                )

                Screen.ROUTINE -> RoutineScreen(
                    routines = routines,
                    classList = viewModel.classList,
                    authUser = authUser,
                    onAddRoutine = { d, c, s, t -> viewModel.addRoutine(d, c, s, t) },
                    onDeleteRoutine = { viewModel.deleteRoutine(it) }
                )

                Screen.RESULTS -> ResultsScreen(
                    results = results,
                    students = students,
                    classList = viewModel.classList,
                    authUser = authUser,
                    onSaveResults = { viewModel.saveResults(it) },
                    onDeleteResult = { viewModel.deleteResult(it) }
                )

                Screen.FEES -> FeesScreen(
                    fees = fees,
                    authUser = authUser,
                    onAddFee = { n, id, c, a, note -> viewModel.addFee(n, id, c, a, note) },
                    onDeleteFee = { viewModel.deleteFee(it) }
                )

                Screen.NOTICE -> NoticeScreen(
                    notices = notices,
                    authUser = authUser,
                    onAddNotice = { t, b, imp -> viewModel.addNotice(t, b, imp) },
                    onDeleteNotice = { viewModel.deleteNotice(it) }
                )

                Screen.GALLERY -> GalleryScreen(
                    galleryItems = gallery,
                    authUser = authUser,
                    onAddGalleryItem = { t, c -> viewModel.addGalleryItem(t, c) },
                    onDeleteGalleryItem = { viewModel.deleteGalleryItem(it) }
                )

                Screen.RULES -> RulesScreen(
                    rules = rules,
                    authUser = authUser,
                    onAddRule = { viewModel.addRule(it) },
                    onUpdateRule = { viewModel.updateRule(it) },
                    onDeleteRule = { viewModel.deleteRule(it) }
                )

                Screen.CONTACT -> ContactScreen(
                    students = students,
                    teachers = teachers
                )

                Screen.PRAYER_TIMES -> PrayerTimesScreen()

                Screen.PROFILE, Screen.SETTINGS -> ProfileScreen(
                    authUser = authUser,
                    onLogin = { r, u, p -> viewModel.login(r, u, p) },
                    onLogout = { viewModel.logout() },
                    onChangeAdminPass = { viewModel.changeAdminPassword(it) },
                    onChangeAttendancePass = { viewModel.changeAttendancePassword(it) }
                )
            }
        }
    }
}

@Composable
fun SubScreenTopBar(
    title: String,
    onBackClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = IslamicGreen,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "ফিরে যান",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun MadrasahBottomBar(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit
) {
    NavigationBar(
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            Triple(Screen.HOME, "হোম", Icons.Default.Home),
            Triple(Screen.NOTICE, "নোটিশ", Icons.Default.Campaign),
            Triple(Screen.PRAYER_TIMES, "নামাজ", Icons.Default.Mosque),
            Triple(Screen.PROFILE, "প্রোফাইল", Icons.Default.Person)
        )

        items.forEach { (screen, label, icon) ->
            val isSelected = currentScreen == screen
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(screen) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = IslamicGreen,
                    selectedTextColor = IslamicGreen,
                    indicatorColor = GreenPillBg,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                )
            )
        }
    }
}

fun getScreenTitle(screen: Screen): String {
    return when (screen) {
        Screen.HOME -> "নূর-এ মদিনা মাদ্রাসা"
        Screen.STUDENTS -> "শিক্ষার্থী তালিকা"
        Screen.TEACHERS -> "শিক্ষক তালিকা"
        Screen.ATTENDANCE -> "ছাত্র হাজিরা"
        Screen.SYLLABUS -> "শ্রেণিভিত্তিক পাঠ্যসূচি"
        Screen.ROUTINE -> "ক্লাস রুটিন"
        Screen.RESULTS -> "পরীক্ষার ফলাফল"
        Screen.FEES -> "ফি ও হিসাব"
        Screen.NOTICE -> "নোটিশ বোর্ড"
        Screen.GALLERY -> "ফটো গ্যালারি"
        Screen.RULES -> "মাদ্রাসার নিয়মাবলি"
        Screen.CONTACT -> "সরাসরি যোগাযোগ ডিরেক্টরি"
        Screen.PRAYER_TIMES -> "আজকের নামাজের সময়সূচি"
        Screen.PROFILE, Screen.SETTINGS -> "অ্যাকাউন্ট ও সেটিংস"
    }
}

fun isNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
