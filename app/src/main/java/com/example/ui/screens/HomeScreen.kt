package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NoticeEntity
import com.example.data.repository.AuthUser
import com.example.ui.Screen
import com.example.ui.theme.BorderLine
import com.example.ui.theme.GreenPillBg
import com.example.ui.theme.GreenPillText
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.IslamicGreenLight
import com.example.ui.theme.NoticeBg
import com.example.ui.theme.NoticeBorder
import com.example.ui.theme.TextInk
import com.example.ui.theme.TextMuted
import com.example.util.BanglaNumberUtils

data class MenuTile(
    val screen: Screen,
    val icon: ImageVector,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val testTag: String
)

@Composable
fun HomeScreen(
    authUser: AuthUser,
    studentCount: Int,
    teacherCount: Int,
    attendanceCount: Int,
    notices: List<NoticeEntity>,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val menuTiles = listOf(
        MenuTile(Screen.SYLLABUS, Icons.Default.MenuBook, "📚", "পাঠ্যসূচি", "শ্রেণিভিত্তিক সিলেবাস", "menu_syllabus"),
        MenuTile(Screen.STUDENTS, Icons.Default.School, "👨‍🎓", "শিক্ষার্থী তালিকা", "শ্রেণিভিত্তিক তালিকা", "menu_students"),
        MenuTile(Screen.TEACHERS, Icons.Default.People, "👩‍🏫", "শিক্ষক তালিকা", "শিক্ষক ও পদবি", "menu_teachers"),
        MenuTile(Screen.ATTENDANCE, Icons.Default.CheckCircle, "✅", "হাজিরা", "দৈনিক উপস্থিতি", "menu_attendance"),
        MenuTile(Screen.ROUTINE, Icons.Default.DateRange, "🕒", "ক্লাস রুটিন", "সময়সূচি ও বিষয়", "menu_routine"),
        MenuTile(Screen.RESULTS, Icons.Default.Grade, "📝", "পরীক্ষার ফলাফল", "ফলাফল ও নম্বর", "menu_results"),
        MenuTile(Screen.FEES, Icons.Default.Payments, "💳", "ফি ও হিসাব", "ফি জমা ও হিসাব", "menu_fees"),
        MenuTile(Screen.NOTICE, Icons.Default.Campaign, "📢", "নোটিশ বোর্ড", "গুরুত্বপূর্ণ ঘোষণা", "menu_notice"),
        MenuTile(Screen.PRAYER_TIMES, Icons.Default.Mosque, "🕌", "নামাজের সময়", "আজকের ৫ ওয়াক্ত", "menu_prayer"),
        MenuTile(Screen.GALLERY, Icons.Default.PhotoLibrary, "🖼️", "ফটো গ্যালারি", "অনুষ্ঠান ও পুরস্কার", "menu_gallery"),
        MenuTile(Screen.RULES, Icons.Default.FormatListNumbered, "📜", "নিয়মাবলি", "মাদ্রাসার নিয়ম", "menu_rules"),
        MenuTile(Screen.CONTACT, Icons.Default.ContactPhone, "☎️", "যোগাযোগ", "ফোন ও ডিরেক্টরি", "menu_contact")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Welcome Header Bar
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(GreenPillBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (authUser.role == "admin") Icons.Default.School else Icons.Default.Person,
                                contentDescription = null,
                                tint = IslamicGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "আসসালামু আলাইকুম,",
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                            Text(
                                text = authUser.name.ifBlank { "সম্মানিত অতিথি" },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextInk
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (authUser.role == "admin") IslamicGreen else GreenPillBg
                        ) {
                            Text(
                                text = if (authUser.role == "admin") "অ্যাডমিন" else "অভিভাবক",
                                color = if (authUser.role == "admin") Color.White else GreenPillText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                text = "লগআউট",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Quick Stats row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "মোট শিক্ষার্থী",
                    value = BanglaNumberUtils.toBangla(studentCount),
                    icon = Icons.Default.School,
                    bgColor = Color(0xFFE8F5E9)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "মোট শিক্ষক",
                    value = BanglaNumberUtils.toBangla(teacherCount),
                    icon = Icons.Default.People,
                    bgColor = Color(0xFFE0F2F1)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "আজকের হাজিরা",
                    value = BanglaNumberUtils.toBangla(attendanceCount),
                    icon = Icons.Default.CheckCircle,
                    bgColor = Color(0xFFFFF8E1)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "মোট নোটিশ",
                    value = BanglaNumberUtils.toBangla(notices.size),
                    icon = Icons.Default.Campaign,
                    bgColor = Color(0xFFFFEBEE)
                )
            }
        }

        // Section Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp, 18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(IslamicGreen)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "মাদ্রাসা ব্যবস্থাপনা মডিউল",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextInk
                )
            }
        }

        // 2-Column Grid of Menu Tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (i in menuTiles.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MenuTileCard(
                            tile = menuTiles[i],
                            onClick = { onNavigate(menuTiles[i].screen) },
                            modifier = Modifier.weight(1f)
                        )
                        if (i + 1 < menuTiles.size) {
                            MenuTileCard(
                                tile = menuTiles[i + 1],
                                onClick = { onNavigate(menuTiles[i + 1].screen) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Latest Notice Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NoticeBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, NoticeBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = Color(0xFFC08200),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "সর্বশেষ নোটিশ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextInk
                            )
                        }

                        Text(
                            text = "সব দেখুন →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = IslamicGreen,
                            modifier = Modifier.clickable { onNavigate(Screen.NOTICE) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (notices.isNotEmpty()) {
                        val latest = notices.first()
                        Text(
                            text = latest.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextInk
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = latest.body,
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = latest.date,
                            fontSize = 10.sp,
                            color = Color(0xFF8D6E63)
                        )
                    } else {
                        Text(
                            text = "বর্তমানে কোনো নতুন নোটিশ নেই",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(0.8.dp, BorderLine),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = IslamicGreen,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextInk
            )
            Text(
                text = title,
                fontSize = 10.sp,
                color = TextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MenuTileCard(
    tile: MenuTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag(tile.testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLine),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GreenPillBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tile.emoji,
                        fontSize = 20.sp
                    )
                }

                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = TextMuted.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = tile.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextInk
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = tile.subtitle,
                fontSize = 11.sp,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
