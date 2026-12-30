package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExamResultEntity
import com.example.data.model.FeeRecordEntity
import com.example.data.model.RoutineEntity
import com.example.data.model.StudentEntity
import com.example.data.model.SyllabusEntity
import com.example.data.repository.AuthUser
import com.example.ui.theme.BorderLine
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GreenPillBg
import com.example.ui.theme.GreenPillText
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.TextInk
import com.example.ui.theme.TextMuted
import com.example.util.BanglaNumberUtils

// ================= SYLLABUS SCREEN =================
@Composable
fun SyllabusScreen(
    syllabusList: List<SyllabusEntity>,
    classList: List<String>,
    authUser: AuthUser,
    onAddSyllabus: (className: String, title: String, description: String) -> Unit,
    onDeleteSyllabus: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedClass by remember { mutableStateOf("সব") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredList = if (selectedClass == "সব") syllabusList else syllabusList.filter { it.className.trim() == selectedClass.trim() }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Class Tabs
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    ClassFilterChip(text = "সব", isSelected = selectedClass == "সব", onClick = { selectedClass = "সব" })
                }
                items(classList) { cls ->
                    ClassFilterChip(text = cls, isSelected = selectedClass == cls, onClick = { selectedClass = cls })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "কোনো পাঠ্যসূচি পাওয়া যায়নি", color = TextMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredList, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = GreenPillBg
                                    ) {
                                        Text(
                                            text = item.className,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GreenPillText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    if (authUser.role == "admin") {
                                        IconButton(onClick = { onDeleteSyllabus(item.id) }, modifier = Modifier.size(48.dp)) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "মুছুন", tint = DangerRed, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = item.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextInk)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = item.description, fontSize = 13.sp, color = TextMuted, lineHeight = 20.sp)
                            }
                        }
                    }
                }
            }
        }

        if (authUser.role == "admin") {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 80.dp),
                containerColor = IslamicGreen,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "সিলেবাস যোগ করুন")
            }
        }
    }

    if (showAddDialog) {
        var cls by remember { mutableStateOf(classList.firstOrNull() ?: "প্রথম শ্রেণি") }
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("নতুন সিলেবাস যোগ করুন") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cls, onValueChange = { cls = it }, label = { Text("শ্রেণি / বিভাগ") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("বিষয় / শিরোনাম") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("সিলেবাসের বিবরণ") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddSyllabus(cls, title, desc)
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

// ================= ROUTINE SCREEN =================
@Composable
fun RoutineScreen(
    routines: List<RoutineEntity>,
    classList: List<String>,
    authUser: AuthUser,
    onAddRoutine: (day: String, className: String, subject: String, time: String) -> Unit,
    onDeleteRoutine: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val days = listOf("সব দিন", "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শনিবার")
    var selectedDay by remember { mutableStateOf("সব দিন") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredList = if (selectedDay == "সব দিন") routines else routines.filter { it.day.trim() == selectedDay.trim() }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Day Selector Tabs
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(days) { day ->
                    ClassFilterChip(text = day, isSelected = selectedDay == day, onClick = { selectedDay = day })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "কোনো রুটিন সূচি নেই", color = TextMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredList, key = { it.id }) { routine ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = IslamicGreen
                                        ) {
                                            Text(text = routine.day, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = GreenPillBg
                                        ) {
                                            Text(text = routine.className, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = GreenPillText, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = routine.subject, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextInk)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = routine.time, fontSize = 12.sp, color = TextMuted)
                                    }
                                }

                                if (authUser.role == "admin") {
                                    IconButton(onClick = { onDeleteRoutine(routine.id) }, modifier = Modifier.size(48.dp)) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "মুছুন", tint = DangerRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (authUser.role == "admin") {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 80.dp),
                containerColor = IslamicGreen,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "রুটিন যোগ করুন")
            }
        }
    }

    if (showAddDialog) {
        var day by remember { mutableStateOf("রবিবার") }
        var cls by remember { mutableStateOf(classList.firstOrNull() ?: "প্রথম শ্রেণি") }
        var subject by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("নতুন ক্লাস রুটিন যোগ করুন") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = day, onValueChange = { day = it }, label = { Text("বার / দিন (যেমন: রবিবার)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cls, onValueChange = { cls = it }, label = { Text("শ্রেণি (যেমন: প্রথম শ্রেণি)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("বিষয় (যেমন: কুরআন মাজিদ)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("সময় (যেমন: সকাল ০৮:০০ - ০৯:০০)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddRoutine(day, cls, subject, time)
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

// ================= RESULTS SCREEN =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    results: List<ExamResultEntity>,
    students: List<StudentEntity>,
    classList: List<String>,
    authUser: AuthUser,
    onSaveResults: (List<ExamResultEntity>) -> Unit,
    onDeleteResult: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedClass by remember { mutableStateOf("প্রথম শ্রেণি") }
    var showAddDialog by remember { mutableStateOf(false) }

    // Group results by (studentId + examName)
    val groupedResults = results
        .filter { it.className.trim() == selectedClass.trim() }
        .groupBy { "${it.studentId}|${it.examName}" }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Class Tabs
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(classList) { cls ->
                    ClassFilterChip(text = cls, isSelected = selectedClass == cls, onClick = { selectedClass = cls })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (groupedResults.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "এই শ্রেণির কোনো পরীক্ষার ফলাফল প্রকাশিত হয়নি", color = TextMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    groupedResults.forEach { (_, resultItems) ->
                        val first = resultItems.first()
                        val totalObtained = resultItems.sumOf { it.mark }
                        val totalFull = resultItems.sumOf { it.totalMark }
                        val percentage = if (totalFull > 0) (totalObtained / totalFull) * 100 else 0.0

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(text = first.studentName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextInk)
                                            Text(text = "আইডি: ${first.studentId} · ${first.examName}", fontSize = 11.sp, color = TextMuted)
                                        }

                                        IconButton(
                                            onClick = {
                                                shareText(
                                                    context,
                                                    "নূর-এ মদিনা মাদ্রাসা - পরীক্ষার ফলাফল\nশিক্ষার্থী: ${first.studentName}\nশ্রেণি: ${first.className}\nপরীক্ষা: ${first.examName}\nসর্বমোট প্রাপ্ত নম্বর: ${BanglaNumberUtils.toBangla(totalObtained.toInt())} / ${BanglaNumberUtils.toBangla(totalFull.toInt())} (${BanglaNumberUtils.toBangla(String.format("%.1f", percentage))}%)"
                                                )
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Share, contentDescription = "শেয়ার করুন", tint = IslamicGreen, modifier = Modifier.size(18.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Subject Breakdown
                                    resultItems.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(text = item.subject, fontSize = 12.sp, color = TextInk)
                                            Text(
                                                text = "${BanglaNumberUtils.toBangla(item.mark.toInt())} / ${BanglaNumberUtils.toBangla(item.totalMark.toInt())}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = IslamicGreen
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(BorderLine)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "সর্বমোট প্রাপ্ত নম্বর", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextInk)
                                        Surface(shape = RoundedCornerShape(8.dp), color = GreenPillBg) {
                                            Text(
                                                text = "${BanglaNumberUtils.toBangla(totalObtained.toInt())} / ${BanglaNumberUtils.toBangla(totalFull.toInt())} (${BanglaNumberUtils.toBangla(String.format("%.1f", percentage))}%)",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GreenPillText,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (authUser.role == "admin") {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 80.dp),
                containerColor = IslamicGreen,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "ফলাফল যোগ করুন")
            }
        }
    }

    if (showAddDialog) {
        val classStudents = students.filter { it.className.trim() == selectedClass.trim() }
        var examName by remember { mutableStateOf("বার্ষিক পরীক্ষা") }
        var subject by remember { mutableStateOf("") }
        var totalMarkStr by remember { mutableStateOf("100") }
        var markStr by remember { mutableStateOf("") }
        var selectedStudent by remember { mutableStateOf(classStudents.firstOrNull()) }
        var studentDropdownExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("নতুন ফলাফল যোগ করুন") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = examName, onValueChange = { examName = it }, label = { Text("পরীক্ষার নাম") }, modifier = Modifier.fillMaxWidth())

                    if (classStudents.isNotEmpty()) {
                        ExposedDropdownMenuBox(
                            expanded = studentDropdownExpanded,
                            onExpandedChange = { studentDropdownExpanded = !studentDropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedStudent?.name ?: "শিক্ষার্থী নির্বাচন করুন",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("শিক্ষার্থী") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = studentDropdownExpanded) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = studentDropdownExpanded,
                                onDismissRequest = { studentDropdownExpanded = false }
                            ) {
                                classStudents.forEach { s ->
                                    DropdownMenuItem(
                                        text = { Text("${s.name} (${s.id})") },
                                        onClick = {
                                            selectedStudent = s
                                            studentDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("বিষয় (যেমন: কুরআন মাজিদ)") }, modifier = Modifier.fillMaxWidth())

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = markStr,
                            onValueChange = { markStr = it },
                            label = { Text("প্রাপ্ত নম্বর") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = totalMarkStr,
                            onValueChange = { totalMarkStr = it },
                            label = { Text("পূর্ণমান") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val student = selectedStudent
                        val mark = markStr.toDoubleOrNull() ?: 0.0
                        val total = totalMarkStr.toDoubleOrNull() ?: 100.0
                        if (student != null && subject.isNotBlank()) {
                            onSaveResults(
                                listOf(
                                    ExamResultEntity(
                                        studentId = student.id,
                                        studentName = student.name,
                                        className = student.className,
                                        examName = examName,
                                        subject = subject,
                                        mark = mark,
                                        totalMark = total
                                    )
                                )
                            )
                        }
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

// ================= FEES SCREEN =================
@Composable
fun FeesScreen(
    fees: List<FeeRecordEntity>,
    authUser: AuthUser,
    onAddFee: (studentName: String, studentId: String, className: String, amount: Double, note: String) -> Unit,
    onDeleteFee: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val totalCollected = fees.sumOf { it.amount }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Total Collection Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = IslamicGreen),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "সর্বমোট ফি আদায়", fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "৳ ${BanglaNumberUtils.toBangla(totalCollected.toInt())} টাকা",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = IslamicGold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color.White.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Payments, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(text = "ফি আদায়ের বিবরণ (${BanglaNumberUtils.toBangla(fees.size)} টি)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextInk)
            Spacer(modifier = Modifier.height(8.dp))

            if (fees.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "কোনো ফি রেকর্ড পাওয়া যায়নি", color = TextMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(fees, key = { it.id }) { fee ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = fee.studentName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextInk)
                                    Text(text = fee.note.ifBlank { "মাসিক ফি" }, fontSize = 12.sp, color = TextMuted)
                                    Text(text = "তারিখ: ${BanglaNumberUtils.toBangla(fee.date)}", fontSize = 10.sp, color = TextMuted)
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "৳ ${BanglaNumberUtils.toBangla(fee.amount.toInt())}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = IslamicGreen
                                    )

                                    if (authUser.role == "admin") {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        IconButton(onClick = { onDeleteFee(fee.id) }, modifier = Modifier.size(48.dp)) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "মুছুন", tint = DangerRed, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (authUser.role == "admin") {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 80.dp),
                containerColor = IslamicGreen,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "ফি রেকর্ড যোগ")
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var id by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("মাসিক বেতন") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("নতুন ফি রেকর্ড যোগ করুন") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("শিক্ষার্থীর নাম *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = id, onValueChange = { id = it }, label = { Text("শিক্ষার্থী আইডি") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("টাকার পরিমাণ (৳) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("বিবরণ / মাস") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = amountStr.toDoubleOrNull() ?: 0.0
                        if (name.isNotBlank() && amount > 0) {
                            onAddFee(name, id, "", amount, note)
                        }
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "শেয়ার করুন"))
}
