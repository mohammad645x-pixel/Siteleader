package com.example.sitelead

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// --- الألوان الموحدة للحالات والمؤشرات ---
private val AccentCyanDark = Color(0xFF38BDF8)
private val AccentCyanLight = Color(0xFF0284C7)
private val StatusDoneGreen = Color(0xFF16A34A)
private val StatusProgressAmber = Color(0xFFD97706)
private val StatusBlockedRed = Color(0xFFDC2626)
private val StatusPendingGray = Color(0xFF64748B)

private data class SitePalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val colorScheme: ColorScheme
)

@Composable
private fun rememberSitePalette(darkTheme: Boolean): SitePalette {
    return remember(darkTheme) {
        if (darkTheme) {
            val bg = Color(0xFF0E1116)
            val surface = Color(0xFF171C24)
            val elevated = Color(0xFF202733)
            val border = Color(0xFF2C3545)
            val primaryText = Color(0xFFF3F6FA)
            val secondaryText = Color(0xFF9AA6B8)
            SitePalette(
                isDark = true,
                bg = bg,
                surface = surface,
                surfaceElevated = elevated,
                border = border,
                textPrimary = primaryText,
                textSecondary = secondaryText,
                accent = AccentCyanDark,
                onAccent = Color(0xFF06202E),
                colorScheme = darkColorScheme(
                    primary = AccentCyanDark,
                    onPrimary = Color(0xFF06202E),
                    background = bg,
                    onBackground = primaryText,
                    surface = surface,
                    onSurface = primaryText,
                    surfaceVariant = elevated,
                    onSurfaceVariant = secondaryText,
                    outline = border
                )
            )
        } else {
            val bg = Color(0xFFF4F6F9)
            val surface = Color(0xFFFFFFFF)
            val elevated = Color(0xFFEAF0F6)
            val border = Color(0xFFD5DEE8)
            val primaryText = Color(0xFF0F172A)
            val secondaryText = Color(0xFF475569)
            SitePalette(
                isDark = false,
                bg = bg,
                surface = surface,
                surfaceElevated = elevated,
                border = border,
                textPrimary = primaryText,
                textSecondary = secondaryText,
                accent = AccentCyanLight,
                onAccent = Color(0xFFFFFFFF),
                colorScheme = lightColorScheme(
                    primary = AccentCyanLight,
                    onPrimary = Color(0xFFFFFFFF),
                    background = bg,
                    onBackground = primaryText,
                    surface = surface,
                    onSurface = primaryText,
                    surfaceVariant = elevated,
                    onSurfaceVariant = secondaryText,
                    outline = border
                )
            )
        }
    }
}

// --- دعم اللغة (عربي / إنجليزي) حسب لغة الجوال ---
private data class UiStrings(
    val isArabic: Boolean,
    val appTitle: String,
    val offlineMode: String,
    val quickReportBtn: String,
    val completedLabel: String,
    val inProgressLabel: String,
    val blockedLabel: String,
    val pendingLabel: String,
    val allLabel: String,
    val allTowersLabel: String,
    val towerPrefix: String,
    val apartmentTasksTab: String,
    val dailyReportsTab: String,
    val crewPrefix: String,
    val notePrefix: String,
    val workersLabel: String,
    val doneUnitsLabel: String,
    val quickReportTitle: String,
    val chooseTowerLabel: String,
    val noteHintLabel: String,
    val saveBtn: String,
    val cancelBtn: String,
    val defaultNote: String
)

@Composable
private fun rememberUiStrings(): UiStrings {
    val isArabic = remember { Locale.getDefault().language.lowercase(Locale.ROOT).startsWith("ar") }
    return remember(isArabic) {
        if (isArabic) {
            UiStrings(
                isArabic = true,
                appTitle = "SiteLead • متابعة الموقع",
                offlineMode = "وضع العمل الميداني (Offline Ready)",
                quickReportBtn = "+ تقرير سريع",
                completedLabel = "مكتمل",
                inProgressLabel = "قيد التنفيذ",
                blockedLabel = "معلّق / ملاحظة",
                pendingLabel = "لم يبدأ",
                allLabel = "الكل",
                allTowersLabel = "كل الأبراج",
                towerPrefix = "برج",
                apartmentTasksTab = "مهام الشقق",
                dailyReportsTab = "التقارير اليومية",
                crewPrefix = "الطاقم",
                notePrefix = "ملاحظة",
                workersLabel = "العمالة",
                doneUnitsLabel = "شقق منجزة",
                quickReportTitle = "تقرير ميداني سريع",
                chooseTowerLabel = "اختر البرج:",
                noteHintLabel = "ملاحظة مختصرة (اختياري)",
                saveBtn = "حفظ التقرير",
                cancelBtn = "إلغاء",
                defaultNote = "تم تحديث إنجاز الموقع."
            )
        } else {
            UiStrings(
                isArabic = false,
                appTitle = "SiteLead • Site Tracker",
                offlineMode = "Field Mode (Offline Ready)",
                quickReportBtn = "+ Quick Report",
                completedLabel = "Completed",
                inProgressLabel = "In Progress",
                blockedLabel = "Blocked / Issue",
                pendingLabel = "Pending",
                allLabel = "All",
                allTowersLabel = "All Towers",
                towerPrefix = "Tower",
                apartmentTasksTab = "Apartment Tasks",
                dailyReportsTab = "Daily Reports",
                crewPrefix = "Crew",
                notePrefix = "Note",
                workersLabel = "Workers",
                doneUnitsLabel = "Done Units",
                quickReportTitle = "Quick Field Report",
                chooseTowerLabel = "Select Tower:",
                noteHintLabel = "Short note (optional)",
                saveBtn = "Save Report",
                cancelBtn = "Cancel",
                defaultNote = "Site progress updated."
            )
        }
    }
}

enum class TaskStageStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    BLOCKED;

    fun label(strings: UiStrings): String = when (this) {
        PENDING -> strings.pendingLabel
        IN_PROGRESS -> strings.inProgressLabel
        COMPLETED -> strings.completedLabel
        BLOCKED -> strings.blockedLabel
    }

    fun color(): Color = when (this) {
        PENDING -> StatusPendingGray
        IN_PROGRESS -> StatusProgressAmber
        COMPLETED -> StatusDoneGreen
        BLOCKED -> StatusBlockedRed
    }
}

private data class DemoApartmentTask(
    val id: Int,
    val tower: String,
    val floorAr: String,
    val floorEn: String,
    val unitCode: String,
    val scopeAr: String,
    val scopeEn: String,
    val teamAr: String,
    val teamEn: String,
    val status: TaskStageStatus,
    val noteAr: String = "",
    val noteEn: String = ""
) {
    fun floor(strings: UiStrings) = if (strings.isArabic) floorAr else floorEn
    fun scope(strings: UiStrings) = if (strings.isArabic) scopeAr else scopeEn
    fun team(strings: UiStrings) = if (strings.isArabic) teamAr else teamEn
    fun note(strings: UiStrings) = if (strings.isArabic) noteAr else noteEn
}

private data class DemoDailyReport(
    val dateAr: String,
    val dateEn: String,
    val tower: String,
    val activeWorkersCount: Int,
    val completedUnitsToday: Int,
    val noteAr: String,
    val noteEn: String
) {
    fun date(strings: UiStrings) = if (strings.isArabic) dateAr else dateEn
    fun note(strings: UiStrings) = if (strings.isArabic) noteAr else noteEn
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApartmentTrackingScreen(
    darkTheme: Boolean = isSystemInDarkTheme()
) {
    val palette = rememberSitePalette(darkTheme = darkTheme)
    val strings = rememberUiStrings()

    MaterialTheme(colorScheme = palette.colorScheme) {
        val towers = remember(strings) { listOf(strings.allLabel, "B1", "B2", "B3", "P1") }
        val statusFilters = remember(strings) {
            listOf(
                strings.allLabel,
                strings.inProgressLabel,
                strings.completedLabel,
                strings.blockedLabel
            )
        }

        var selectedTower by remember { mutableStateOf("B1") }
        var selectedStatusFilter by remember(strings) { mutableStateOf(strings.allLabel) }
        var selectedTab by remember { mutableIntStateOf(0) }
        var showQuickReportSheet by remember { mutableStateOf(false) }

        var tasks by remember {
            mutableStateOf(
                listOf(
                    DemoApartmentTask(
                        id = 1,
                        tower = "B1",
                        floorAr = "الطابق 04",
                        floorEn = "Floor 04",
                        unitCode = "B1-401",
                        scopeAr = "تمديد مواسير Chilled Water + عزل",
                        scopeEn = "Chilled Water piping + insulation",
                        teamAr = "فريق راجيش (4 عمال)",
                        teamEn = "Rajesh Crew (4 workers)",
                        status = TaskStageStatus.COMPLETED
                    ),
                    DemoApartmentTask(
                        id = 2,
                        tower = "B1",
                        floorAr = "الطابق 04",
                        floorEn = "Floor 04",
                        unitCode = "B1-402",
                        scopeAr = "تركيب وحدة FCU + محابس DN20",
                        scopeEn = "FCU installation + DN20 valve kit",
                        teamAr = "فريق كمار (3 عمال)",
                        teamEn = "Kumar Crew (3 workers)",
                        status = TaskStageStatus.IN_PROGRESS,
                        noteAr = "بانتظار اختبار الضغط",
                        noteEn = "Awaiting pressure test"
                    ),
                    DemoApartmentTask(
                        id = 3,
                        tower = "B1",
                        floorAr = "الطابق 04",
                        floorEn = "Floor 04",
                        unitCode = "B1-403",
                        scopeAr = "لحام خطوط رئيسية 6010",
                        scopeEn = "6010 electrode main line welding",
                        teamAr = "فريق سليم (2 عمال)",
                        teamEn = "Salim Crew (2 workers)",
                        status = TaskStageStatus.BLOCKED,
                        noteAr = "تعارض مع دكت التكييف",
                        noteEn = "Clash with HVAC duct"
                    ),
                    DemoApartmentTask(
                        id = 4,
                        tower = "B1",
                        floorAr = "الطابق 05",
                        floorEn = "Floor 05",
                        unitCode = "B1-501",
                        scopeAr = "تثبيت حمالات واختبار ميول الصرف",
                        scopeEn = "Hanger supports & condensate slope check",
                        teamAr = "فريق راجيش (4 عمال)",
                        teamEn = "Rajesh Crew (4 workers)",
                        status = TaskStageStatus.PENDING
                    ),
                    DemoApartmentTask(
                        id = 5,
                        tower = "B2",
                        floorAr = "الطابق 02",
                        floorEn = "Floor 02",
                        unitCode = "B2-204",
                        scopeAr = "تركيب Valve Package + ثيرمومتر",
                        scopeEn = "Valve package + thermowell fit-out",
                        teamAr = "فريق كمار (3 عمال)",
                        teamEn = "Kumar Crew (3 workers)",
                        status = TaskStageStatus.COMPLETED
                    ),
                    DemoApartmentTask(
                        id = 6,
                        tower = "P1",
                        floorAr = "البوديوم",
                        floorEn = "Podium",
                        unitCode = "P1-Z03",
                        scopeAr = "عزل حراري وتغليف ألمنيوم",
                        scopeEn = "Thermal insulation & aluminum cladding",
                        teamAr = "فريق سليم (2 عمال)",
                        teamEn = "Salim Crew (2 workers)",
                        status = TaskStageStatus.IN_PROGRESS
                    )
                )
            )
        }

        var dailyReports by remember {
            mutableStateOf(
                listOf(
                    DemoDailyReport(
                        dateAr = "اليوم • 10 ديسمبر",
                        dateEn = "Today • Dec 10",
                        tower = "B1",
                        activeWorkersCount = 9,
                        completedUnitsToday = 3,
                        noteAr = "إنجاز تمديدات الشقق 401 و402 وتجهيز 403 للفحص.",
                        noteEn = "Completed piping in 401 & 402; prepared 403 for inspection."
                    ),
                    DemoDailyReport(
                        dateAr = "أمس • 09 ديسمبر",
                        dateEn = "Yesterday • Dec 09",
                        tower = "B1",
                        activeWorkersCount = 8,
                        completedUnitsToday = 4,
                        noteAr = "إنهاء لحام الرايزر الرئيسي الطابق الثالث بدون ملاحظات.",
                        noteEn = "Finished main riser welding on Floor 03 with zero snags."
                    )
                )
            )
        }

        val filteredTasks = tasks.filter { task ->
            val towerMatch = selectedTower == strings.allLabel || task.tower == selectedTower
            val statusMatch = selectedStatusFilter == strings.allLabel || task.status.label(strings) == selectedStatusFilter
            towerMatch && statusMatch
        }

        val completedCount = tasks.count { it.status == TaskStageStatus.COMPLETED }
        val inProgressCount = tasks.count { it.status == TaskStageStatus.IN_PROGRESS }
        val blockedCount = tasks.count { it.status == TaskStageStatus.BLOCKED }

        Scaffold(
            containerColor = palette.bg,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = palette.surface,
                        titleContentColor = palette.textPrimary
                    ),
                    title = {
                        Column {
                            Text(
                                text = strings.appTitle,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.offlineMode,
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }
                    },
                    actions = {
                        FilledTonalButton(
                            onClick = { showQuickReportSheet = true },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = palette.accent.copy(alpha = 0.15f),
                                contentColor = palette.accent
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(strings.quickReportBtn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiBox(strings.completedLabel, "$completedCount/${tasks.size}", StatusDoneGreen, palette, Modifier.weight(1f))
                    KpiBox(strings.inProgressLabel, "$inProgressCount", StatusProgressAmber, palette, Modifier.weight(1f))
                    KpiBox(strings.blockedLabel, "$blockedCount", StatusBlockedRed, palette, Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surface)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SegmentTabButton(
                        text = "${strings.apartmentTasksTab} (${filteredTasks.size})",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    )
                    SegmentTabButton(
                        text = "${strings.dailyReportsTab} (${dailyReports.size})",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (selectedTab == 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        towers.forEach { tower ->
                            val isSelected = selectedTower == tower
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedTower = tower },
                                label = {
                                    Text(
                                        text = if (tower == strings.allLabel) strings.allTowersLabel else "${strings.towerPrefix} $tower",
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = palette.surface,
                                    labelColor = palette.textSecondary,
                                    selectedContainerColor = palette.accent,
                                    selectedLabelColor = palette.onAccent
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = palette.border
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        statusFilters.forEach { statusLabel ->
                            val active = selectedStatusFilter == statusLabel
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) palette.surfaceElevated else Color.Transparent)
                                    .clickable { selectedStatusFilter = statusLabel }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = statusLabel,
                                    fontSize = 12.sp,
                                    color = if (active) palette.accent else palette.textSecondary,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredTasks, key = { it.id }) { task ->
                            ApartmentTaskCard(
                                task = task,
                                strings = strings,
                                palette = palette,
                                onCycleStatus = {
                                    val nextStatus = when (task.status) {
                                        TaskStageStatus.PENDING -> TaskStageStatus.IN_PROGRESS
                                        TaskStageStatus.IN_PROGRESS -> TaskStageStatus.COMPLETED
                                        TaskStageStatus.COMPLETED -> TaskStageStatus.BLOCKED
                                        TaskStageStatus.BLOCKED -> TaskStageStatus.PENDING
                                    }
                                    tasks = tasks.map {
                                        if (it.id == task.id) it.copy(status = nextStatus) else it
                                    }
                                }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(dailyReports) { report ->
                            DailyReportCard(report = report, strings = strings, palette = palette)
                        }
                    }
                }
            }

            if (showQuickReportSheet) {
                QuickReportDialog(
                    defaultTower = if (selectedTower == strings.allLabel) "B1" else selectedTower,
                    strings = strings,
                    palette = palette,
                    onDismiss = { showQuickReportSheet = false },
                    onSave = { tower, workers, doneUnits, note ->
                        val finalNote = note.ifBlank { strings.defaultNote }
                        dailyReports = listOf(
                            DemoDailyReport(
                                dateAr = "الآن • اليوم",
                                dateEn = "Now • Today",
                                tower = tower,
                                activeWorkersCount = workers,
                                completedUnitsToday = doneUnits,
                                noteAr = finalNote,
                                noteEn = finalNote
                            )
                        ) + dailyReports
                        showQuickReportSheet = false
                        selectedTab = 1
                    }
                )
            }
        }
    }
}

@Composable
private fun KpiBox(
    title: String,
    value: String,
    accent: Color,
    palette: SitePalette,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = palette.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = accent)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SegmentTabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    palette: SitePalette,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) palette.surfaceElevated else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) palette.textPrimary else palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ApartmentTaskCard(
    task: DemoApartmentTask,
    strings: UiStrings,
    palette: SitePalette,
    onCycleStatus: () -> Unit
) {
    val statusColor = task.status.color()
    Surface(
        color = palette.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.accent.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = task.unitCode,
                            color = palette.accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = task.floor(strings),
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )
                }

                Surface(
                    onClick = onCycleStatus,
                    color = statusColor.copy(alpha = 0.14f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = task.status.label(strings),
                            color = statusColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = task.scope(strings),
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${strings.crewPrefix}: ${task.team(strings)}",
                color = palette.textSecondary,
                fontSize = 13.sp
            )

            val currentNote = task.note(strings)
            if (currentNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.surfaceElevated)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${strings.notePrefix}: $currentNote",
                        color = StatusProgressAmber,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyReportCard(
    report: DemoDailyReport,
    strings: UiStrings,
    palette: SitePalette
) {
    Surface(
        color = palette.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = report.date(strings),
                    color = palette.accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "${strings.towerPrefix} ${report.tower}",
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = report.note(strings),
                color = palette.textPrimary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "${strings.workersLabel}: ${report.activeWorkersCount}",
                    color = palette.textSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "${strings.doneUnitsLabel}: ${report.completedUnitsToday}",
                    color = StatusDoneGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun QuickReportDialog(
    defaultTower: String,
    strings: UiStrings,
    palette: SitePalette,
    onDismiss: () -> Unit,
    onSave: (tower: String, workers: Int, doneUnits: Int, note: String) -> Unit
) {
    val towerOptions = listOf("B1", "B2", "B3", "P1")
    var tower by remember { mutableStateOf(defaultTower) }
    var workers by remember { mutableIntStateOf(6) }
    var doneUnits by remember { mutableIntStateOf(2) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = { Text(strings.quickReportTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(strings.chooseTowerLabel, fontSize = 13.sp, color = palette.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    towerOptions.forEach { item ->
                        FilterChip(
                            selected = tower == item,
                            onClick = { tower = item },
                            label = { Text(item) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${strings.workersLabel}: $workers", fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { if (workers > 1) workers-- }) { Text("-") }
                        OutlinedButton(onClick = { workers++ }) { Text("+") }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${strings.doneUnitsLabel}: $doneUnits", fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { if (doneUnits > 0) doneUnits-- }) { Text("-") }
                        OutlinedButton(onClick = { doneUnits++ }) { Text("+") }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.noteHintLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(tower, workers, doneUnits, note) }) {
                Text(strings.saveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelBtn, color = palette.textSecondary)
            }
        }
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Dark Mode")
@Composable
private fun ApartmentTrackingDarkPreview() {
    ApartmentTrackingScreen(darkTheme = true)
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Light Mode")
@Composable
private fun ApartmentTrackingLightPreview() {
    ApartmentTrackingScreen(darkTheme = false)
}
