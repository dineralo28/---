package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GalleryItemEntity
import com.example.data.model.MadrasahRuleEntity
import com.example.data.model.NoticeEntity
import com.example.data.model.StudentEntity
import com.example.data.model.TeacherEntity
import com.example.data.repository.AuthUser
import com.example.ui.theme.BorderLine
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GreenPillBg
import com.example.ui.theme.GreenPillText
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.IslamicGreenDark
import com.example.ui.theme.NoticeBg
import com.example.ui.theme.NoticeBorder
import com.example.ui.theme.TextInk
import com.example.ui.theme.TextMuted
import com.example.util.BanglaNumberUtils

// ================= NOTICE SCREEN =================
@Composable
fun NoticeScreen(
    notices: List<NoticeEntity>,
    authUser: AuthUser,
    onAddNotice: (title: String, body: String, isImportant: Boolean) -> Unit,
    onDeleteNotice: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }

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
                Text(text = "মাদ্রাসার নোটিশ বোর্ড (${BanglaNumberUtils.toBangla(notices.size)} টি)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextInk)

                if (authUser.role == "admin") {
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("নোটিশ দিন", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (notices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "কোনো নোটিশ পাওয়া যায়নি", color = TextMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notices, key = { it.id }) { notice ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = NoticeBg),
                            border = androidx.compose.foundation.BorderStroke(1.dp, NoticeBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = notice.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextInk)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(text = notice.date, fontSize = 11.sp, color = Color(0xFF8D6E63))
                                    }

                                    Row {
                                        IconButton(
                                            onClick = {
                                                shareText(context, "নূর-এ মদিনা মাদ্রাসা নোটিশ\n${notice.title}\nতারিখ: ${notice.date}\n\n${notice.body}")
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Share, contentDescription = "শেয়ার", tint = IslamicGreen, modifier = Modifier.size(18.dp))
                                        }

                                        if (authUser.role == "admin") {
                                            IconButton(onClick = { onDeleteNotice(notice.id) }, modifier = Modifier.size(48.dp)) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "মুছুন", tint = DangerRed, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = notice.body, fontSize = 13.sp, color = TextInk, lineHeight = 20.sp)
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
                Icon(imageVector = Icons.Default.Add, contentDescription = "নোটিশ লিখুন")
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("নতুন নোটিশ প্রকাশ") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("শিরোনাম *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("বিস্তারিত নোটিশ *") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && body.isNotBlank()) {
                            onAddNotice(title, body, true)
                        }
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
                ) {
                    Text("প্রকাশ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

// ================= RULES SCREEN =================
@Composable
fun RulesScreen(
    rules: List<MadrasahRuleEntity>,
    authUser: AuthUser,
    onAddRule: (ruleText: String) -> Unit,
    onUpdateRule: (MadrasahRuleEntity) -> Unit,
    onDeleteRule: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingRule by remember { mutableStateOf<MadrasahRuleEntity?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "মাদ্রাসার সাধারণ নিয়মাবলি ও আচরণবিধি", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextInk)
            Spacer(modifier = Modifier.height(10.dp))

            if (rules.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "কোনো নিয়ম নথিভুক্ত নেই", color = TextMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(rules) { index, rule ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                                    Surface(shape = CircleShape, color = GreenPillBg, modifier = Modifier.size(26.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = BanglaNumberUtils.toBangla(index + 1), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GreenPillText)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = rule.ruleText, fontSize = 13.sp, color = TextInk, lineHeight = 20.sp)
                                }

                                if (authUser.role == "admin") {
                                    Row {
                                        IconButton(onClick = { editingRule = rule }, modifier = Modifier.size(48.dp)) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = "এডিট", modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(onClick = { onDeleteRule(rule.id) }, modifier = Modifier.size(48.dp)) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "মুছুন", tint = DangerRed, modifier = Modifier.size(16.dp))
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
                Icon(imageVector = Icons.Default.Add, contentDescription = "নিয়ম যোগ করুন")
            }
        }
    }

    if (showAddDialog) {
        var ruleText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("নতুন নিয়ম যোগ করুন") },
            text = {
                OutlinedTextField(value = ruleText, onValueChange = { ruleText = it }, label = { Text("নিয়ম বিবরণ") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ruleText.isNotBlank()) onAddRule(ruleText)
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

    editingRule?.let { rule ->
        var ruleText by remember { mutableStateOf(rule.ruleText) }
        AlertDialog(
            onDismissRequest = { editingRule = null },
            title = { Text("নিয়ম পরিবর্তন করুন") },
            text = {
                OutlinedTextField(value = ruleText, onValueChange = { ruleText = it }, label = { Text("নিয়ম বিবরণ") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ruleText.isNotBlank()) onUpdateRule(rule.copy(ruleText = ruleText))
                        editingRule = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
                ) {
                    Text("হালনাগাদ")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingRule = null }) { Text("বাতিল") }
            }
        )
    }
}

// ================= GALLERY SCREEN =================
@Composable
fun GalleryScreen(
    galleryItems: List<GalleryItemEntity>,
    authUser: AuthUser,
    onAddGalleryItem: (title: String, category: String) -> Unit,
    onDeleteGalleryItem: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "ফটো গ্যালারি ও অনুষ্ঠানমালা (${BanglaNumberUtils.toBangla(galleryItems.size)} টি)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextInk)
            Spacer(modifier = Modifier.height(10.dp))

            if (galleryItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "কোনো গ্যালারি রেকর্ড নেই", color = TextMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(galleryItems, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .background(IslamicGreenDark),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.madrasah_logo),
                                        contentDescription = item.title,
                                        modifier = Modifier.size(110.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Black.copy(alpha = 0.6f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = item.category,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = IslamicGold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = item.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextInk)
                                        Text(text = "তারিখ: ${BanglaNumberUtils.toBangla(item.date)}", fontSize = 11.sp, color = TextMuted)
                                    }

                                    if (authUser.role == "admin") {
                                        IconButton(onClick = { onDeleteGalleryItem(item.id) }, modifier = Modifier.size(48.dp)) {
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
                Icon(imageVector = Icons.Default.Add, contentDescription = "অনুষ্ঠান যোগ করুন")
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("পুরস্কার বিতরণ") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("নতুন অনুষ্ঠান / গ্যালারি রেকর্ড") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("অনুষ্ঠানের নাম *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("বিভাগ (যেমন: মাহফিল, প্রতিযোগিতা)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) onAddGalleryItem(title, cat)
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

// ================= CONTACT DIRECTORY SCREEN =================
@Composable
fun ContactScreen(
    students: List<StudentEntity>,
    teachers: List<TeacherEntity>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }

    val filteredTeachers = teachers.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true) || it.phone.contains(query)
    }
    val filteredStudents = students.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true) || it.phone.contains(query) || it.id.contains(query, ignoreCase = true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("নাম বা ফোন নম্বর দিয়ে খুঁজুন...", fontSize = 13.sp) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = TextMuted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Teacher contacts
            if (filteredTeachers.isNotEmpty()) {
                item {
                    Text(text = "শিক্ষকবৃন্দের যোগাযোগ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = IslamicGreen)
                }
                items(filteredTeachers) { teacher ->
                    ContactItemCard(
                        name = teacher.name,
                        sub = teacher.designation,
                        phone = teacher.phone,
                        onCall = { dialPhoneNumber(context, teacher.phone) }
                    )
                }
            }

            // Student contacts
            if (filteredStudents.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "শিক্ষার্থী ও অভিভাবকদের যোগাযোগ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = IslamicGreen)
                }
                items(filteredStudents) { student ->
                    ContactItemCard(
                        name = student.name,
                        sub = "${student.className} · আইডি: ${student.id}",
                        phone = student.phone,
                        onCall = { dialPhoneNumber(context, student.phone) }
                    )
                }
            }
        }
    }
}

@Composable
fun ContactItemCard(name: String, sub: String, phone: String, onCall: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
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
                Text(text = name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextInk)
                Text(text = sub, fontSize = 11.sp, color = TextMuted)
                Text(text = BanglaNumberUtils.toBangla(phone), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = IslamicGreen)
            }

            Button(
                onClick = onCall,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(imageVector = Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "কল", fontSize = 12.sp)
            }
        }
    }
}

// ================= PRAYER TIMES SCREEN =================
@Composable
fun PrayerTimesScreen(modifier: Modifier = Modifier) {
    val prayerList = listOf(
        Triple("ফজর", "০৫:১৫ মি.", "সকাল"),
        Triple("যোহর", "১২:১৫ মি.", "দুপুর"),
        Triple("আসর", "০৪:০০ মি.", "বিকাল"),
        Triple("মাগরিব", "০৫:৩০ মি.", "সন্ধ্যা"),
        Triple("ইশা", "০৭:০০ মি.", "রাত"),
        Triple("জুম'আ", "০১:৩০ মি.", "দুপুর (শুক্রবার)")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = IslamicGreen)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "আজকের নামাজের সময়সূচি", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = BanglaNumberUtils.getFormattedBanglaDate(), fontSize = 12.sp, color = IslamicGold)
                }
            }
        }

        items(prayerList) { (name, time, period) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = GreenPillBg, modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Default.Mosque, contentDescription = null, tint = IslamicGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextInk)
                            Text(text = period, fontSize = 11.sp, color = TextMuted)
                        }
                    }

                    Text(text = time, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = IslamicGreen)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = NoticeBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, NoticeBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "রাসূলুল্লাহ (ﷺ) বলেছেন:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextInk)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "“নামাজ হলো দীনের স্তম্ভ; যে তা কায়েম করল, সে যেন দীনকে প্রতিষ্ঠিত করল।”",
                        fontSize = 12.sp,
                        color = Color(0xFF6D4C41),
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

// ================= PROFILE & LOGIN SCREEN =================
@Composable
fun ProfileScreen(
    authUser: AuthUser,
    onLogin: (role: String, name: String, pass: String) -> Boolean,
    onLogout: () -> Unit,
    onChangeAdminPass: (String) -> Unit,
    onChangeAttendancePass: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAdminPassDialog by remember { mutableStateOf(false) }
    var showAttPassDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!authUser.isLoggedIn) {
            item {
                LoginCard(onLogin = onLogin)
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(GreenPillBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = IslamicGreen, modifier = Modifier.size(36.dp))
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = authUser.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextInk)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = IslamicGreen) {
                            Text(
                                text = if (authUser.role == "admin") "অ্যাডমিন (Admin)" else "অভিভাবক (Guardian)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "লগআউট করুন", color = DangerRed, fontSize = 13.sp)
                        }
                    }
                }
            }

            if (authUser.role == "admin") {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = "নিরাপত্তা ও পাসওয়ার্ড সেটিংস", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextInk)
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = { showAdminPassDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "অ্যাডমিন পাসওয়ার্ড পরিবর্তন", fontSize = 12.sp)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = { showAttPassDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "হাজিরা পাসওয়ার্ড পরিবর্তন", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Madrasah Information
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "প্রতিষ্ঠান পরিচিতি", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextInk)
                    Spacer(modifier = Modifier.height(8.dp))
                    StudentInfoRow("প্রতিষ্ঠানের নাম", "নূর-এ মদিনা মাদ্রাসা")
                    StudentInfoRow("ধরন", "কওমি ও নূরানি মাদ্রাসা")
                    StudentInfoRow("বিভাগ", "হিফজুল কুরআন, নূরানি ও কিতাব")
                    StudentInfoRow("ঠিকানা", "মাদ্রাসাপাড়া, সদর, বাংলাদেশ")
                    StudentInfoRow("যোগাযোগ", "01711-223344")
                }
            }
        }
    }

    if (showAdminPassDialog) {
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdminPassDialog = false },
            title = { Text("অ্যাডমিন পাসওয়ার্ড পরিবর্তন") },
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
                        onChangeAdminPass(newPass)
                        showAdminPassDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminPassDialog = false }) { Text("বাতিল") }
            }
        )
    }

    if (showAttPassDialog) {
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAttPassDialog = false },
            title = { Text("হাজিরা পাসওয়ার্ড পরিবর্তন") },
            text = {
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("নতুন পাসওয়ার্ড") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onChangeAttendancePass(newPass)
                        showAttPassDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAttPassDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
fun LoginCard(onLogin: (role: String, name: String, pass: String) -> Boolean) {
    var role by remember { mutableStateOf("admin") }
    var username by remember { mutableStateOf("admin") }
    var password by remember { mutableStateOf("1234") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(text = "অ্যাপ লগইন", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = IslamicGreen)
            Text(text = "আপনার অ্যাকাউন্টের ধরন নির্বাচন করে প্রবেশ করুন", fontSize = 12.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(14.dp))

            // Role toggle
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClassFilterChip(text = "অ্যাডমিন", isSelected = role == "admin", onClick = {
                    role = "admin"
                    username = "admin"
                    password = "1234"
                })
                ClassFilterChip(text = "অভিভাবক", isSelected = role == "guardian", onClick = {
                    role = "guardian"
                    username = "অভিভাবক"
                    password = ""
                })
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("নাম / ইউজার আইডি *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (role == "admin") {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("অ্যাডমিন পাসওয়ার্ড *") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = { onLogin(role, username, password) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
            ) {
                Text(text = "প্রবেশ করুন", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (role == "admin") "ডেমো অ্যাডমিন: admin / 1234" else "অভিভাবক হিসেবে সরাসরি প্রবেশ করতে পারবেন",
                fontSize = 11.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
