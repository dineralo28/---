package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TimeToLeave
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceEntity
import com.example.data.model.StudentEntity
import com.example.data.repository.AuthUser
import com.example.ui.theme.BorderLine
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GreenPillBg
import com.example.ui.theme.GreenPillText
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.TextInk
import com.example.ui.theme.TextMuted
import com.example.util.BanglaNumberUtils

@Composable
fun AttendanceScreen(
    students: List<StudentEntity>,
    attendanceRecords: List<AttendanceEntity>,
    classList: List<String>,
    selectedClass: String,
    selectedDate: String,
    isUnlocked: Boolean,
    authUser: AuthUser,
    onClassSelected: (String) -> Unit,
    onDateSelected: (String) -> Unit,
    onUnlock: (String) -> Boolean,
    onSaveAttendance: (List<AttendanceEntity>) -> Unit,
    onChangeAttendancePassword: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isUnlocked && authUser.role != "admin") {
        AttendanceLockView(onUnlock = onUnlock)
        return
    }

    val classStudents = students.filter { it.className.trim() == selectedClass.trim() }

    // Map studentId to their attendance status
    val statusMap = remember(classStudents, selectedDate, attendanceRecords) {
        val map = mutableStateMapOf<String, String>()
        classStudents.forEach { student ->
            val prior = attendanceRecords.find { it.studentId == student.id && it.date == selectedDate }
            map[student.id] = prior?.status ?: "উপস্থিত"
        }
        map
    }

    var showPasswordDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Date and class bar
        item {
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = IslamicGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "তারিখ: ${BanglaNumberUtils.toBangla(selectedDate)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextInk)
                        }

                        if (authUser.role == "admin") {
                            Text(
                                text = "পাসওয়ার্ড পরিবর্তন",
                                fontSize = 11.sp,
                                color = IslamicGreen,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clickable { showPasswordDialog = true }
                                    .padding(4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = "শ্রেণি নির্বাচন করুন:", fontSize = 12.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(classList) { cls ->
                            ClassFilterChip(
                                text = cls,
                                isSelected = selectedClass == cls,
                                onClick = { onClassSelected(cls) }
                            )
                        }
                    }
                }
            }
        }

        // Attendance marking section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$selectedClass - হাজিরা তালিকা (${BanglaNumberUtils.toBangla(classStudents.size)} জন)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextInk
                )

                // Summary
                val presentCount = classStudents.count { statusMap[it.id] == "উপস্থিত" }
                val absentCount = classStudents.count { statusMap[it.id] == "অনুপস্থিত" }
                Text(
                    text = "উপস্থিত: ${BanglaNumberUtils.toBangla(presentCount)} | অনুপস্থিত: ${BanglaNumberUtils.toBangla(absentCount)}",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }

        if (classStudents.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "এই শ্রেণিতে কোনো শিক্ষার্থী নেই", fontSize = 13.sp, color = TextMuted)
                    }
                }
            }
        } else {
            items(classStudents, key = { it.id }) { student ->
                val currentStatus = statusMap[student.id] ?: "উপস্থিত"
                StudentAttendanceRow(
                    student = student,
                    currentStatus = currentStatus,
                    canEdit = authUser.role == "admin",
                    onStatusChange = { newStatus ->
                        statusMap[student.id] = newStatus
                    }
                )
            }

            if (authUser.role == "admin") {
                item {
                    Button(
                        onClick = {
                            val listToSave = classStudents.map { student ->
                                AttendanceEntity(
                                    studentId = student.id,
                                    studentName = student.name,
                                    className = student.className,
                                    date = selectedDate,
                                    status = statusMap[student.id] ?: "উপস্থিত"
                                )
                            }
                            onSaveAttendance(listToSave)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "এই শ্রেণির হাজিরা সংরক্ষণ করুন", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Attendance history / log
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "সর্বশেষ হাজিরার রেকর্ড",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextInk
            )
        }

        val recentRecords = attendanceRecords.take(15)
        if (recentRecords.isEmpty()) {
            item {
                Text(text = "এখনো কোনো হাজিরা রেকর্ড নেই", fontSize = 12.sp, color = TextMuted)
            }
        } else {
            items(recentRecords) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(0.8.dp, BorderLine)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "${record.studentName} (${record.className})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextInk)
                            Text(text = "তারিখ: ${BanglaNumberUtils.toBangla(record.date)}", fontSize = 11.sp, color = TextMuted)
                        }

                        val (statusBg, statusColor) = when (record.status) {
                            "উপস্থিত" -> GreenPillBg to GreenPillText
                            "অনুপস্থিত" -> Color(0xFFFFEBEE) to DangerRed
                            else -> Color(0xFFFFF8E1) to Color(0xFFC08200)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusBg
                        ) {
                            Text(
                                text = record.status,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPasswordDialog) {
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("হাজিরার পাসওয়ার্ড পরিবর্তন") },
            text = {
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("নতুন পাসওয়ার্ড (কমপক্ষে ৪ অক্ষর)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onChangeAttendancePassword(newPass)
                        showPasswordDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
fun StudentAttendanceRow(
    student: StudentEntity,
    currentStatus: String,
    canEdit: Boolean,
    onStatusChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = student.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextInk)
                Text(text = "আইডি: ${student.id}", fontSize = 11.sp, color = TextMuted)
            }

            if (canEdit) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AttendanceOptionChip(
                        text = "উপস্থিত",
                        isSelected = currentStatus == "উপস্থিত",
                        activeColor = IslamicGreen,
                        onClick = { onStatusChange("উপস্থিত") }
                    )
                    AttendanceOptionChip(
                        text = "অনুপস্থিত",
                        isSelected = currentStatus == "অনুপস্থিত",
                        activeColor = DangerRed,
                        onClick = { onStatusChange("অনুপস্থিত") }
                    )
                    AttendanceOptionChip(
                        text = "ছুটি",
                        isSelected = currentStatus == "ছুটি",
                        activeColor = Color(0xFFC08200),
                        onClick = { onStatusChange("ছুটি") }
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (currentStatus == "উপস্থিত") GreenPillBg else Color(0xFFFFEBEE)
                ) {
                    Text(
                        text = currentStatus,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentStatus == "উপস্থিত") GreenPillText else DangerRed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AttendanceOptionChip(
    text: String,
    isSelected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) activeColor else Color(0xFFF1F5F2),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else TextInk,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun AttendanceLockView(onUnlock: (String) -> Boolean) {
    var pass by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(0.9f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(GreenPillBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = IslamicGreen, modifier = Modifier.size(28.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "ছাত্র হাজিরা লক করা",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextInk
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "ছাত্র হাজিরা দেখতে বা দিতে পাসওয়ার্ড লিখুন (ডিফল্ট: ২৪৬৮)",
                    fontSize = 12.sp,
                    color = TextMuted,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = pass,
                    onValueChange = {
                        pass = it
                        errorMsg = null
                    },
                    label = { Text("হাজিরার পাসওয়ার্ড") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = errorMsg ?: "", color = DangerRed, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (!onUnlock(pass)) {
                            errorMsg = "পাসওয়ার্ড সঠিক নয়। ডিফল্ট: 2468"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
                ) {
                    Text("প্রবেশ করুন", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
