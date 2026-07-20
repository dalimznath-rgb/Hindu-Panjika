package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.PanjikaViewModel
import com.example.ui.theme.MyApplicationTheme
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                PanjikaApp()
            }
        }
    }
}

@Composable
fun PanjikaApp() {
    val context = LocalContext.current
    val viewModel: PanjikaViewModel = viewModel(
        factory = PanjikaViewModel.Factory(context.applicationContext as android.app.Application)
    )

    val currentTab = remember { mutableStateOf(0) } // 0: Panchang, 1: Mantras, 2: Rasifal, 3: Diary

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { PanjikaTopAppBar() },
        bottomBar = {
            PanjikaBottomNavBar(currentTab = currentTab.value) { tabIndex ->
                currentTab.value = tabIndex
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentTab.value) {
                0 -> PanchangTabScreen(viewModel)
                1 -> MantrasTabScreen(viewModel)
                2 -> RasifalTabScreen(viewModel)
                3 -> DiaryTabScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanjikaTopAppBar() {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.WbSunny,
                    contentDescription = "Sun Icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "HINDU PANJIKA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.DarkMode,
                    contentDescription = "Moon Icon",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.shadow(4.dp)
    )
}

@Composable
fun PanjikaBottomNavBar(currentTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        modifier = Modifier.testTag("bottom_nav_bar")
    ) {
        NavigationBarItem(
            selected = currentTab == 0,
            onClick = { onTabSelected(0) },
            icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = "Panchang") },
            label = { Text("Panchang", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag("nav_panchang")
        )
        NavigationBarItem(
            selected = currentTab == 1,
            onClick = { onTabSelected(1) },
            icon = { Icon(Icons.Filled.Hearing, contentDescription = "Mantras") },
            label = { Text("Mantras", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag("nav_mantras")
        )
        NavigationBarItem(
            selected = currentTab == 2,
            onClick = { onTabSelected(2) },
            icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = "Horoscope") },
            label = { Text("Horoscope", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag("nav_horoscope")
        )
        NavigationBarItem(
            selected = currentTab == 3,
            onClick = { onTabSelected(3) },
            icon = { Icon(Icons.Filled.Book, contentDescription = "My Diary") },
            label = { Text("My Diary", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag("nav_diary")
        )
    }
}

// ==========================================
// SCREEN 1: PANCHANG & DUAL CALENDAR
// ==========================================
@Composable
fun PanchangTabScreen(viewModel: PanjikaViewModel) {
    val panchang by viewModel.panchang.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val notes by viewModel.notesForSelectedDate.collectAsStateWithLifecycle()

    var showAddNoteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Dual interactive month calendar component
        DualCalendarCard(
            selectedYear = selectedYear,
            selectedMonth = selectedMonth,
            selectedDay = selectedDay,
            onDateSelected = { y, m, d -> viewModel.selectDate(y, m, d) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Date navigation header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.selectPreviousDay() },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .testTag("prev_day_btn")
            ) {
                Icon(Icons.Filled.ArrowBackIosNew, contentDescription = "Previous Day", tint = MaterialTheme.colorScheme.primary)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = panchang.bengaliDateText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${panchang.dayOfWeek}, ${panchang.gregorianDate}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            IconButton(
                onClick = { viewModel.selectNextDay() },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .testTag("next_day_btn")
            ) {
                Icon(Icons.Filled.ArrowForwardIos, contentDescription = "Next Day", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Fasting / Festival Alerts Banner if any
        if (panchang.festivals.isNotEmpty() || panchang.fastingRequired != "No Fast") {
            FestivalsBanner(panchang)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Daily Auspicious Times Card
        AuspiciousTimesCard(panchang)

        Spacer(modifier = Modifier.height(16.dp))

        // Full Vedic Panchang Attributes list
        PanchangAttributesCard(panchang)

        Spacer(modifier = Modifier.height(16.dp))

        // Daily Mantra Recommended Card
        DailyMantraRecommendationCard(panchang, viewModel)

        Spacer(modifier = Modifier.height(16.dp))

        // Local Notes section for the day
        DayNotesSection(notes, onAddNoteClick = { showAddNoteDialog = true }, onDeleteClick = { viewModel.deleteNote(it) })

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showAddNoteDialog) {
        AddNoteDialog(
            onDismiss = { showAddNoteDialog = false },
            onSave = { title, desc ->
                viewModel.addNote(title, desc)
                showAddNoteDialog = false
            }
        )
    }
}

@Composable
fun DualCalendarCard(
    selectedYear: Int,
    selectedMonth: Int,
    selectedDay: Int,
    onDateSelected: (Int, Int, Int) -> Unit
) {
    val monthsEng = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val monthsBng = listOf(
        "বৈশাখ-জ্যৈষ্ঠ", "জ্যৈষ্ঠ-আষাঢ়", "আষাঢ়-শ্রাবণ", "শ্রাবণ-ভাদ্র",
        "ভাদ্র-আশ্বিন", "আশ্বিন-কার্তিক", "কার্তিক-অগ্রহায়ণ", "অগ্রহায়ণ-পৌষ",
        "পৌষ-মাঘ", "মাঘ-ফাল্গুন", "ফাল্গুন-চৈত্র", "চৈত্র-বৈশাখ"
    )

    // Calendar Math
    val cal = remember(selectedYear, selectedMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }

    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

    // Offset: Mon=0, Tue=1, ... Sun=6
    val offset = when (firstDayOfWeek) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0 // Sunday
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Calendar Header Month Nav
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    var m = selectedMonth - 1
                    var y = selectedYear
                    if (m < 1) {
                        m = 12
                        y -= 1
                    }
                    onDateSelected(y, m, 1)
                }) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Prev Month", tint = MaterialTheme.colorScheme.primary)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${monthsEng[selectedMonth - 1]} $selectedYear",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "বঙ্গাব্দ: ${monthsBng[(selectedMonth + 8) % 12]}", // Approximate Bengali Month alignment
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Medium
                    )
                }

                IconButton(onClick = {
                    var m = selectedMonth + 1
                    var y = selectedYear
                    if (m > 12) {
                        m = 1
                        y += 1
                    }
                    onDateSelected(y, m, 1)
                }) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Next Month", tint = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Weekday Labels
            val weekDaysEn = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            val weekDaysBn = listOf("সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি", "রবি")

            Row(modifier = Modifier.fillMaxWidth()) {
                for (i in 0..6) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = weekDaysBn[i], fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(text = weekDaysEn[i], fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Grid of Days
            val totalCells = 42 // 6 rows of 7 cells
            var dayNum = 1

            for (row in 0..5) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (col in 0..6) {
                        val cellIndex = row * 7 + col
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cellIndex >= offset && dayNum <= maxDays) {
                                val currentDay = dayNum
                                val isSelected = currentDay == selectedDay

                                // Procedural Bengali Day for cell subscript display
                                val bDayInfo = PanjikaEngine.getPanchangForDate(selectedYear, selectedMonth, currentDay)
                                val hasFestival = bDayInfo.festivals.isNotEmpty() && bDayInfo.isAuspiciousDay

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                hasFestival -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .border(
                                            width = if (isSelected) 0.dp else 1.dp,
                                            color = if (hasFestival) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onDateSelected(selectedYear, selectedMonth, currentDay) }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = currentDay.toString(),
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                        // Bengali Date Subscript
                                        Text(
                                            text = PanjikaEngine.formatBengaliNumber(bDayInfo.bengaliDay),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.secondary
                                        )
                                    }

                                    // Festival indicator tiny dot
                                    if (hasFestival && !isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .align(Alignment.TopEnd)
                                                .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                                        )
                                    }
                                }
                                dayNum++
                            } else {
                                Box(modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FestivalsBanner(panchang: DailyPanchang) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Festival,
                    contentDescription = "Festival Bell",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "FESTIVALS & HOLIDAYS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            panchang.festivalsBengali.forEachIndexed { idx, fest ->
                Text(
                    text = "• $fest (${panchang.festivals[idx]})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }

            if (panchang.fastingRequired != "No Fast") {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Spa,
                        contentDescription = "Fasting Vrata",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Vrata Fasting: ${panchang.fastingRequiredBengali} (${panchang.fastingRequired})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun AuspiciousTimesCard(panchang: DailyPanchang) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = "Timing Icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AUSPICIOUS & TIME WINDOWS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    TimeItem(
                        title = "Amrita Yoga (অমৃতযোগ)",
                        time = panchang.amritaYogaBengali,
                        isAuspicious = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TimeItem(
                        title = "Mahendra Yoga (মাহেন্দ্র)",
                        time = panchang.mahendraYogaBengali,
                        isAuspicious = true
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    TimeItem(
                        title = "Rahu Kalam (রাহুকাল)",
                        time = panchang.rahuKalamBengali,
                        isAuspicious = false
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TimeItem(
                        title = "Bar / Kala Bela (বারবেলা)",
                        time = panchang.barBelaBengali,
                        isAuspicious = false
                    )
                }
            }
        }
    }
}

@Composable
fun TimeItem(title: String, time: String, isAuspicious: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isAuspicious) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.03f),
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = 0.5.dp,
                color = if (isAuspicious) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else Color.LightGray.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(8.dp)
    ) {
        Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isAuspicious) MaterialTheme.colorScheme.primary else Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = time, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun PanchangAttributesCard(panchang: DailyPanchang) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Widgets,
                    contentDescription = "Panchang Attributes",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DAILY VEDIC PANCHANGA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Grid list of key attributes
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PanchangRow(labelBn = "তিথি (Tithi)", valBn = panchang.tithiBengali, valEn = panchang.tithi)
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                PanchangRow(labelBn = "নক্ষত্র (Nakshatra)", valBn = panchang.nakshatraBengali, valEn = panchang.nakshatra)
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                PanchangRow(labelBn = "যোগ (Yoga)", valBn = panchang.yogaBengali, valEn = panchang.yoga)
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                PanchangRow(labelBn = "করণ (Karana)", valBn = panchang.karanaBengali, valEn = panchang.karana)
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "সূর্যোদয় (Sunrise)", fontSize = 11.sp, color = Color.Gray)
                        Text(text = panchang.sunrise, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "সূর্যাস্ত (Sunset)", fontSize = 11.sp, color = Color.Gray)
                        Text(text = panchang.sunset, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PanchangRow(labelBn: String, valBn: String, valEn: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = labelBn, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        Column(horizontalAlignment = Alignment.End) {
            Text(text = valBn, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = valEn, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun DailyMantraRecommendationCard(panchang: DailyPanchang, viewModel: PanjikaViewModel) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Spa,
                        contentDescription = "Spiritual Lotus",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RECOMMENDED MANTRA",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                TextButton(
                    onClick = {
                        viewModel.setMantra(
                            title = "Daily Recommended Mantra",
                            text = panchang.dailyMantra,
                            meaning = panchang.dailyMantraTranslation
                        )
                    },
                    modifier = Modifier.testTag("play_recommendation_btn")
                ) {
                    Icon(Icons.Filled.PlayCircle, contentDescription = "Chant Recommended", modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Chant", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = panchang.dailyMantra,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = panchang.dailyMantraTranslation,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun DayNotesSection(
    notes: List<PanjikaNote>,
    onAddNoteClick: () -> Unit,
    onDeleteClick: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Day Notes & Vratas",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Button(
                onClick = onAddNoteClick,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("add_note_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Note Icon", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Note", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (notes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.EditCalendar,
                        contentDescription = "No Notes",
                        tint = Color.Gray,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No private notes or special fast reminders added for this day.",
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                notes.forEach { note ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = note.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = note.description, fontSize = 12.sp, color = Color.Gray)
                            }
                            IconButton(
                                onClick = { onDeleteClick(note.id) },
                                modifier = Modifier.testTag("delete_note_${note.id}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 2: MANTRAS & Luminous Breathing Lotus Visualizer
// ==========================================
@Composable
fun MantrasTabScreen(viewModel: PanjikaViewModel) {
    val isPlaying by viewModel.isMantraPlaying.collectAsStateWithLifecycle()
    val activeTitle by viewModel.activeMantraTitle.collectAsStateWithLifecycle()
    val activeText by viewModel.activeMantraText.collectAsStateWithLifecycle()
    val activeMeaning by viewModel.activeMantraMeaning.collectAsStateWithLifecycle()

    val mantras = listOf(
        Triple("Ganesha Mantra", "ॐ श्री गणेशाय नमः॥", "Obeisance to Lord Ganesha, the pioneer of auspicious beginnings."),
        Triple("Durga Mantra", "ॐ सर्वमंगल मांगल्ये शिवे सर्वार्थ साधिकে। शरण्ये त्र्यम्बके गौरि नारायणि नमोऽस्तु ते॥", "Praise to Goddess Durga who is all auspicious and protects her devotees."),
        Triple("Shiva Panchakshari", "ॐ नमः शिवाय।", "Obeisance to the absolute pure auspicious Lord Shiva."),
        Triple("Maha Mrityunjaya", "ॐ त्र्यम्बकं यजामहे सुगन्धिं पुष्टिवर्धनम्। उर्वारुकमिव बन्धनान्मृत्योर्मुक्षीय माऽमृतात्॥", "Great death-conquering mantra seeking health, liberation, and immortality."),
        Triple("Saraswati Mantra", "ॐ ऐं सरस्वत्यै नमः।", "Salutations to Devi Saraswati, Goddess of intellect, literature, and art."),
        Triple("Kali Mantra", "ॐ क्रीं कालिकायै नमः।", "Salutations to Divine Mother Kali, who removes absolute ignorance and darkness."),
        Triple("Lakshmi Mantra", "ॐ श्रीं महालक्ष्म्यै नमः।", "Salutations to Goddess Lakshmi, bestower of absolute prosperity.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Sacred Puja Mantra Chanting Hub",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Listen offline and align your breath with traditional spiritual frequencies.",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Large Premium Breathing Lotus mandala canvas visualizer
        BreathingLotusVisualizer(isPlaying)

        Spacer(modifier = Modifier.height(16.dp))

        // Audio Player controls box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = activeTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = activeText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = activeMeaning,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Playback Control Button
                IconButton(
                    onClick = { viewModel.toggleMantraPlayback() },
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .testTag("toggle_playback_btn")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Play or Pause playback",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // List of all Mantras
        Text(
            text = "Select Mantra to Chant",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            mantras.forEach { (title, text, meaning) ->
                val isSelected = activeTitle == title
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { viewModel.setMantra(title, text, meaning) }
                        .border(
                            width = if (isSelected) 1.5.dp else 0.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected && isPlaying) Icons.Filled.VolumeUp else Icons.Filled.LibraryMusic,
                            contentDescription = "Mantra music icon",
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = text,
                                fontSize = 13.sp,
                                maxLines = 1,
                                color = Color.Gray
                            )
                        }

                        if (isSelected && isPlaying) {
                            Text(
                                text = "CHANTING",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun BreathingLotusVisualizer(isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "lotus_breath")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .size(180.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        // Glowing Background pulse aura
        Box(
            modifier = Modifier
                .fillMaxSize()
                .scale(if (isPlaying) pulseScale else 0.95f)
                .shadow(12.dp, CircleShape, clip = false)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = if (isPlaying) 0.35f else 0.12f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )

        // Custom canvas that draws the rotating sacred Lotus
        val primaryColor = MaterialTheme.colorScheme.primary
        val secondaryColor = MaterialTheme.colorScheme.secondary

        Canvas(
            modifier = Modifier
                .fillMaxSize(0.8f)
                .scale(if (isPlaying) pulseScale else 0.95f)
                .rotate(if (isPlaying) rotationAngle else 0f)
        ) {
            val center = Offset(size.width / 2, size.height / 2)
            val baseRadius = size.width / 4

            // Draw a sacred golden mandala ring
            drawCircle(
                color = secondaryColor.copy(alpha = 0.4f),
                radius = baseRadius * 1.5f,
                style = Stroke(width = 1.dp.toPx())
            )

            // Draw 8 overlapping petals
            for (i in 0..7) {
                val angleRad = (i * 45) * Math.PI / 180
                val petalCenter = Offset(
                    center.x + (baseRadius * 0.5f * Math.cos(angleRad)).toFloat(),
                    center.y + (baseRadius * 0.5f * Math.sin(angleRad)).toFloat()
                )

                val path = Path().apply {
                    // Petal curve starting from center, sweeping out, and back
                    moveTo(center.x, center.y)
                    val control1 = Offset(
                        center.x + (baseRadius * 1.3f * Math.cos(angleRad - 0.25)).toFloat(),
                        center.y + (baseRadius * 1.3f * Math.sin(angleRad - 0.25)).toFloat()
                    )
                    val tip = Offset(
                        center.x + (baseRadius * 1.8f * Math.cos(angleRad)).toFloat(),
                        center.y + (baseRadius * 1.8f * Math.sin(angleRad)).toFloat()
                    )
                    val control2 = Offset(
                        center.x + (baseRadius * 1.3f * Math.cos(angleRad + 0.25)).toFloat(),
                        center.y + (baseRadius * 1.3f * Math.sin(angleRad + 0.25)).toFloat()
                    )

                    quadraticTo(control1.x, control1.y, tip.x, tip.y)
                    quadraticTo(control2.x, control2.y, center.x, center.y)
                }

                drawPath(
                    path = path,
                    color = primaryColor.copy(alpha = 0.15f)
                )

                drawPath(
                    path = path,
                    color = primaryColor.copy(alpha = 0.7f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Draw inner gold core
            drawCircle(
                color = secondaryColor,
                radius = 12.dp.toPx()
            )
            drawCircle(
                color = primaryColor,
                radius = 6.dp.toPx()
            )
        }
    }
}

// Helpers for canvas scaling
private fun Modifier.scale(scale: Float): Modifier = this.then(
    Modifier.graphicsLayer(scaleX = scale, scaleY = scale)
)

// ==========================================
// SCREEN 3: VEDIC RASIFAL HOROSCOPE GRID
// ==========================================
@Composable
fun RasifalTabScreen(viewModel: PanjikaViewModel) {
    val selectedRashi by viewModel.selectedRashi.collectAsStateWithLifecycle()
    val activeDetail = HoroscopeData.getDetailByName(selectedRashi)

    var showDetailDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Vedic Rashi Horoscope (রাশিফল)",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Tap on your Vedic Zodiac sign to view personalized traditional predictions.",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Grid of 12 Rashi
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .height(380.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(HoroscopeData.rashiList) { rashi ->
                val isSelected = selectedRashi == rashi.nameEn
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            viewModel.selectRashi(rashi.nameEn)
                            showDetailDialog = true
                        }
                        .border(
                            width = if (isSelected) 1.5.dp else 0.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = rashi.symbol,
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = rashi.sanskritName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = rashi.nameBn.split(" ")[0], // Bengali name
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick View Card for currently selected Rashi
        Text(
            text = "Active Forecast Summary: ${activeDetail.nameBn}",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = activeDetail.symbol, fontSize = 32.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = activeDetail.nameEn, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = "Ruler: ${activeDetail.rulerBengali} (${activeDetail.ruler})", fontSize = 12.sp, color = Color.Gray)
                        }
                    }

                    Button(
                        onClick = { showDetailDialog = true },
                        modifier = Modifier.testTag("full_forecast_btn")
                    ) {
                        Text("Full Forecast", fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Daily Mantra Guidance",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = activeDetail.generalForecastBn,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = activeDetail.generalForecastEn,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showDetailDialog) {
        RashiDetailDialog(rashi = activeDetail) {
            showDetailDialog = false
        }
    }
}

@Composable
fun RashiDetailDialog(rashi: RashiDetail, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .shadow(16.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header with large symbol
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = rashi.symbol, fontSize = 42.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = rashi.nameEn, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                            Text(text = rashi.nameBn, fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dismiss_rashi_dialog")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Detail")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                Spacer(modifier = Modifier.height(12.dp))

                // Astro quick parameters grid
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Ruler (অধিপতি)", fontSize = 11.sp, color = Color.Gray)
                        Text(text = "${rashi.rulerBengali} (${rashi.ruler.split(" ")[0]})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Element (তত্ত্ব)", fontSize = 11.sp, color = Color.Gray)
                        Text(text = "${rashi.elementBengali} (${rashi.element.split(" ")[0]})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Lucky Numbers", fontSize = 11.sp, color = Color.Gray)
                        Text(text = rashi.luckyNumber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Lucky Color", fontSize = 11.sp, color = Color.Gray)
                        Text(text = "${rashi.luckyColorBengali} (${rashi.luckyColor})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Traits
                AstroSection(title = "Core Traits (চরিত্র ও বৈশিষ্ট্য)", textBn = rashi.traitsBn, textEn = rashi.traitsEn)

                Spacer(modifier = Modifier.height(12.dp))

                // Career Forecast
                AstroSection(title = "Career & Wealth (কর্ম ও অর্থ)", textBn = rashi.careerWealthBn, textEn = rashi.careerWealthEn)

                Spacer(modifier = Modifier.height(12.dp))

                // Love & Family
                AstroSection(title = "Family & Relations (পরিবার ও সম্পর্ক)", textBn = rashi.familyLoveBn, textEn = rashi.familyLoveEn)

                Spacer(modifier = Modifier.height(12.dp))

                // Health
                AstroSection(title = "Health (শরীর ও স্বাস্থ্য)", textBn = rashi.healthBn, textEn = rashi.healthEn)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
fun AstroSection(title: String, textBn: String, textEn: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.04f), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = textBn, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        Text(text = textEn, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))
    }
}

// ==========================================
// SCREEN 4: MY PRIVATE DIARY & EVENTS LIST
// ==========================================
@Composable
fun DiaryTabScreen(viewModel: PanjikaViewModel) {
    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "My Personal Panjika Companion",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "View and coordinate all private fast entries, vratas, and customized calendar events.",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (allNotes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = "Empty Journal",
                        tint = Color.LightGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your sacred calendar diary is empty.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Navigate to any day in the Panchang tab, then select 'Add Note' to create reminders for fasts (Vrata) or puja details.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("notes_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(allNotes) { note ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Event,
                                        contentDescription = "Event Date",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = note.dateString,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteNote(note.id) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("delete_diary_note_${note.id}")
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = note.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = note.description,
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Jump to date option
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        val parts = note.dateString.split("-")
                                        if (parts.size == 3) {
                                            viewModel.selectDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Launch, contentDescription = "Jump", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Jump to this Calendar Day", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SHARED DIALOGS
// ==========================================
@Composable
fun AddNoteDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    var isTitleError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Add Custom Vrata / Reminder",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) isTitleError = false
                    },
                    label = { Text("Event Title (e.g. Durga Puja Fast)") },
                    isError = isTitleError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_note_title_input"),
                    shape = RoundedCornerShape(10.dp)
                )

                if (isTitleError) {
                    Text(text = "Title cannot be empty!", color = MaterialTheme.colorScheme.error, fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Description Input
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Details or ritual requirements") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("dialog_note_desc_input"),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dialog_cancel_btn")
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                isTitleError = true
                            } else {
                                onSave(title, desc)
                            }
                        },
                        modifier = Modifier.testTag("dialog_save_btn")
                    ) {
                        Text("Save Event")
                    }
                }
            }
        }
    }
}
