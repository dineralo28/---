package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TeacherEntity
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
fun TeachersScreen(
    teachers: List<TeacherEntity>,
    authUser: AuthUser,
    onAddTeacher: (name: String, designation: String, father: String, village: String, phone: String) -> Unit,
    onUpdateTeacher: (TeacherEntity) -> Unit,
    onDeleteTeacher: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTeacher by remember { mutableStateOf<TeacherEntity?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "সম্মানিত শিক্ষকবৃন্দ (${BanglaNumberUtils.toBangla(teachers.size)} জন)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextInk
                )

                if (authUser.role == "admin") {
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("শিক্ষক যোগ", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (teachers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "👩‍🏫", fontSize = 42.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "কোনো শিক্ষক যোগ করা হয়নি",
                            fontSize = 14.sp,
                            color = TextMuted
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(teachers, key = { it.id }) { teacher ->
                        TeacherCard(
                            teacher = teacher,
                            isAdmin = authUser.role == "admin",
                            onCall = { dialPhoneNumber(context, teacher.phone) },
                            onEdit = { editingTeacher = teacher },
                            onDelete = { onDeleteTeacher(teacher.id) }
                        )
                    }
                }
            }
        }

        if (authUser.role == "admin") {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 80.dp)
                    .testTag("fab_add_teacher"),
                containerColor = IslamicGreen,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "শিক্ষক যোগ করুন")
            }
        }
    }

    if (showAddDialog) {
        TeacherFormDialog(
            initialTeacher = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, desig, father, village, phone ->
                onAddTeacher(name, desig, father, village, phone)
                showAddDialog = false
            }
        )
    }

    editingTeacher?.let { teacher ->
        TeacherFormDialog(
            initialTeacher = teacher,
            onDismiss = { editingTeacher = null },
            onConfirm = { name, desig, father, village, phone ->
                onUpdateTeacher(
                    teacher.copy(
                        name = name,
                        designation = desig,
                        father = father,
                        village = village,
                        phone = phone
                    )
                )
                editingTeacher = null
            }
        )
    }
}

@Composable
fun TeacherCard(
    teacher: TeacherEntity,
    isAdmin: Boolean,
    onCall: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
                    Text(
                        text = teacher.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextInk
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GreenPillBg
                    ) {
                        Text(
                            text = teacher.designation,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GreenPillText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Button(
                    onClick = onCall,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "কল করুন", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            StudentInfoRow("পিতার নাম", teacher.father.ifBlank { "তথ্য নেই" })
            StudentInfoRow("গ্রামের নাম", teacher.village.ifBlank { "তথ্য নেই" })
            StudentInfoRow("মোবাইল নম্বর", BanglaNumberUtils.toBangla(teacher.phone))

            if (isAdmin) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "এডিট", fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    var showDeleteConfirm by remember { mutableStateOf(false) }

                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = DangerRed, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "মুছুন", fontSize = 11.sp, color = DangerRed)
                    }

                    if (showDeleteConfirm) {
                        AlertDialog(
                            onDismissRequest = { showDeleteConfirm = false },
                            title = { Text("মুছে ফেলার নিশ্চিতকরণ") },
                            text = { Text("'${teacher.name}' শিক্ষকের তথ্য মুছে ফেলতে চান?") },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showDeleteConfirm = false
                                        onDelete()
                                    }
                                ) {
                                    Text("হ্যাঁ, মুছুন", color = DangerRed)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDeleteConfirm = false }) {
                                    Text("বাতিল")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherFormDialog(
    initialTeacher: TeacherEntity?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, designation: String, father: String, village: String, phone: String) -> Unit
) {
    var name by remember { mutableStateOf(initialTeacher?.name ?: "") }
    var designation by remember { mutableStateOf(initialTeacher?.designation ?: "সহকারী শিক্ষক") }
    var father by remember { mutableStateOf(initialTeacher?.father ?: "") }
    var village by remember { mutableStateOf(initialTeacher?.village ?: "") }
    var phone by remember { mutableStateOf(initialTeacher?.phone ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialTeacher == null) "নতুন শিক্ষক যোগ করুন" else "শিক্ষকের তথ্য পরিবর্তন",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextInk
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("শিক্ষকের নাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = designation,
                    onValueChange = { designation = it },
                    label = { Text("পদবি / বিভাগ *") },
                    placeholder = { Text("যেমন: প্রধান শিক্ষক, হিফজ শিক্ষক") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = father,
                    onValueChange = { father = it },
                    label = { Text("পিতার নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text("গ্রামের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(name, designation, father, village, phone)
                },
                colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
