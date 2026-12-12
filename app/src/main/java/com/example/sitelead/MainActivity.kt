package com.example.sitelead

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sitelead.dashboard.DashboardStats
import com.example.sitelead.data.*
import com.example.sitelead.ui.theme.SiteLeadColors
import com.example.sitelead.ui.theme.SiteLeadCardShape
import com.example.sitelead.ui.theme.SiteLeadNumberFont
import com.example.sitelead.ui.theme.SiteLeadTheme
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as SiteleaderApplication).repository
        val uiPreferences = UiPreferences(applicationContext)
        setContent { FieldApp(repository, uiPreferences) }
    }
}

private enum class Screen(val en: String, val ar: String) {
    DASHBOARD("Today", "اليوم"),
    SITE("Site Selection", "اختيار الموقع"),
    TOWERS("Towers & Service Areas", "الأبراج ومناطق الخدمات"),
    FLOORS("Floor Selection", "اختيار الطابق"),
    APARTMENTS("Apartment Selection", "اختيار الشقة"),
    HVAC("Apartment HVAC Works", "أعمال التكييف داخل الشقة"),
    ATTENDANCE("Attendance", "الحضور"),
    REPORTS("Daily Report", "التقرير اليومي"),
    IMPORT("Excel Status", "حالة Excel"),
    TOWER_SUMMARY("Tower Summary", "ملخص الأبراج")
}

private fun uid() = UUID.randomUUID().toString()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FieldApp(repository: SiteleaderRepository, uiPreferences: UiPreferences) {
    val backStack = remember { mutableStateListOf(Screen.DASHBOARD) }
    val screen = backStack.last()
    fun navigate(destination: Screen) {
        if (backStack.lastOrNull() != destination) backStack.add(destination)
    }
    fun navigateBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
    BackHandler(enabled = screen != Screen.DASHBOARD) {
        navigateBack()
    }
    var arabic by remember { mutableStateOf(uiPreferences.arabic) }
    var dark by remember { mutableStateOf(uiPreferences.darkTheme) }
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now().toEpochDay() }
    var contextReady by remember { mutableStateOf(false) }
    var contextRestoreError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(repository) {
        runCatching { repository.restoreAppState() }
            .onSuccess { contextReady = true }
            .onFailure { contextRestoreError = it.message ?: "Could not restore saved project context." }
    }

    val sites by repository.observeSites().collectAsState(initial = emptyList())
    val appState by repository.observeAppState().collectAsState(initial = null)
    val activeSiteId = appState?.activeSiteId
    val stats by repository.observeDashboard(activeSiteId, today).collectAsState(initial = DashboardStats())
    val activeParentId = appState?.activeParentId
    val activeParentType = appState?.activeParentType
    val activeFloorId = appState?.activeFloorId
    val activeApartmentId = appState?.activeApartmentId
    val activeApartment by (if (activeApartmentId == null) flowOf(null) else repository.observeApartment(activeApartmentId)).collectAsState(initial = null)
    val workers by (if (activeSiteId == null) flowOf(emptyList<WorkerEntity>()) else repository.observeWorkers(activeSiteId)).collectAsState(initial = emptyList())
    val attendance by (if (activeSiteId == null) flowOf(emptyList<AttendanceRecordEntity>()) else repository.observeAttendance(activeSiteId, today)).collectAsState(initial = emptyList())
    var operationMessage by remember { mutableStateOf<String?>(null) }

    val towers by (if (activeSiteId == null) flowOf(emptyList<TowerEntity>())
        else repository.observeTowers(activeSiteId)).collectAsState(initial = emptyList())
    val towerSummaries by (if (activeSiteId == null) flowOf(emptyList<TowerSummaryRow>())
        else repository.observeTowerSummaries(activeSiteId)).collectAsState(initial = emptyList())
    val workerWorkLog by (if (activeSiteId == null) flowOf(emptyList<WorkerWorkLogRow>())
        else repository.observeWorkerWorkLog(activeSiteId)).collectAsState(initial = emptyList())
    val serviceAreas by (if (activeSiteId == null) flowOf(emptyList<ServiceAreaEntity>())
        else repository.observeServiceAreas(activeSiteId)).collectAsState(initial = emptyList())
    val floors by (if (activeParentId == null) flowOf(emptyList<FloorEntity>())
        else repository.observeFloors(activeParentId)).collectAsState(initial = emptyList())
    val apartments by (if (activeFloorId == null) flowOf(emptyList<ApartmentEntity>())
        else repository.observeApartments(activeFloorId)).collectAsState(initial = emptyList())
    val tasks by (if (activeApartmentId == null) flowOf(emptyList<HvacWorkTaskEntity>())
        else repository.observeTasks(activeApartmentId)).collectAsState(initial = emptyList())

    val activeSiteName = sites.firstOrNull { it.id == activeSiteId }?.name
    val activeApartmentLabel = activeApartment?.unitNumber
    val activeFloorLabel = floors.firstOrNull { it.id == activeFloorId }?.displayName
    val activeParentLabel = when (activeParentType) {
        "TOWER" -> towers.firstOrNull { it.id == activeParentId }?.let { "${it.name} • ${it.code}" }
        "SERVICE_AREA" -> serviceAreas.firstOrNull { it.id == activeParentId }?.let { "${it.name} • ${it.code}" }
        else -> null
    }
    val activeContextLabel = listOfNotNull(activeSiteName, activeParentLabel, activeFloorLabel, activeApartmentLabel?.let { if (arabic) "الشقة $it" else "Apartment $it" }).joinToString(" / ")

    fun saveState(change: (AppStateEntity) -> AppStateEntity, onSaved: () -> Unit = {}) {
        scope.launch {
            runCatching { repository.updateAppState(change) }
                .onSuccess { onSaved() }
                .onFailure { operationMessage = if (arabic) "تعذر حفظ سياق الموقع المحدد." else "Could not save the selected project context." }
        }
    }

    if (!contextReady) {
        SiteLeadTheme(darkTheme = dark) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    if (contextRestoreError == null) CircularProgressIndicator()
                    Text(
                        contextRestoreError ?: if (arabic) "جارٍ استعادة سياق المشروع المحفوظ..." else "Restoring saved project context...",
                        modifier = Modifier.padding(20.dp),
                        color = if (contextRestoreError == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                    )
                    if (contextRestoreError != null) {
                        TextButton(onClick = {
                            contextRestoreError = null
                            scope.launch { runCatching { repository.restoreAppState() }.onSuccess { contextReady = true }.onFailure { contextRestoreError = it.message } }
                        }) { Text(if (arabic) "إعادة المحاولة" else "Retry") }
                    }
                }
            }
        }
        return
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        SiteLeadTheme(darkTheme = dark) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            if (screen != Screen.DASHBOARD) {
                                IconButton(onClick = { navigateBack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (arabic) "رجوع" else "Back")
                                }
                            }
                        },
                        title = {
                            Column {
                                Text(if (screen == Screen.DASHBOARD) "SiteLead" else if (arabic) screen.ar else screen.en, fontWeight = FontWeight.Bold)
                                Text(
                                    activeContextLabel.ifBlank { if (arabic) "لا يوجد سياق موقع محدد" else "No active project context" },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        },
                        actions = {
                            TextButton(onClick = {
                                val nextArabic = !arabic
                                arabic = nextArabic
                                uiPreferences.arabic = nextArabic
                            }) {
                                Text(if (arabic) "EN" else "عربي")
                            }
                            IconButton(onClick = {
                                val nextDark = !dark
                                dark = nextDark
                                uiPreferences.darkTheme = nextDark
                            }) {
                                Icon(
                                    if (dark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = if (dark) "Light theme" else "Dark theme"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (screen) {
                        Screen.DASHBOARD -> item {
                            DashboardScreen(
                                stats = stats,
                                activeSiteName = activeSiteName,
                                activeContextLabel = activeContextLabel,
                                towers = towers,
                                activeApartmentLabel = activeApartmentLabel,
                                tasks = tasks,
                                arabic = arabic,
                                onOpen = { navigate(it) },
                                onAdvanceTask = { task ->
                                    scope.launch {
                                        repository.updateTaskStatus(task.id, HvacTaskStatus.next(task.status))
                                    }
                                }
                            )
                        }

                        Screen.SITE -> item {
                            SiteSelectionScreen(
                                sites = sites,
                                activeSiteId = activeSiteId,
                                arabic = arabic,
                                onSelect = { site ->
                                    saveState({ it.copy(activeSiteId = site.id, activeParentId = null, activeParentType = null, activeFloorId = null, activeApartmentId = null) }) { navigate(Screen.TOWERS) }
                                },
                                onAdd = { name, code ->
                                    scope.launch {
                                        runCatching { repository.addSite(SiteEntity(uid(), name.trim(), code.trim().uppercase())) }
                                            .onSuccess { operationMessage = if (arabic) "تمت إضافة الموقع" else "Site added" }
                                            .onFailure { operationMessage = if (arabic) "تعذرت إضافة الموقع؛ تحقق من الرمز." else "Could not add site; check the code." }
                                    }
                                }
                            )
                        }

                        Screen.TOWERS -> item {
                            TowerServiceAreasScreen(
                                siteName = activeSiteName,
                                towers = towers,
                                serviceAreas = serviceAreas,
                                activeParentId = activeParentId,
                                arabic = arabic,
                                onSelectTower = { tower ->
                                    saveState({ it.copy(activeParentId = tower.id, activeParentType = "TOWER", activeFloorId = null, activeApartmentId = null) }) { navigate(Screen.FLOORS) }
                                },
                                onSelectServiceArea = { area ->
                                    saveState({ it.copy(activeParentId = area.id, activeParentType = "SERVICE_AREA", activeFloorId = null, activeApartmentId = null) }) { navigate(Screen.FLOORS) }
                                },
                                onAddTower = { name, code ->
                                    if (activeSiteId != null) scope.launch {
                                        runCatching { repository.addTower(TowerEntity(uid(), activeSiteId, name.trim(), code.trim().uppercase())) }
                                            .onSuccess { operationMessage = if (arabic) "تمت إضافة البرج" else "Tower added" }
                                            .onFailure { operationMessage = if (arabic) "تعذرت إضافة البرج؛ تحقق من الرمز." else "Could not add tower; check the code." }
                                    }
                                },
                                onAddServiceArea = { name, code ->
                                    if (activeSiteId != null) scope.launch {
                                        runCatching { repository.addServiceArea(ServiceAreaEntity(uid(), activeSiteId, name.trim(), code.trim().uppercase())) }
                                            .onSuccess { operationMessage = if (arabic) "تمت إضافة منطقة الخدمات" else "Service area added" }
                                            .onFailure { operationMessage = if (arabic) "تعذرت الإضافة؛ تحقق من الرمز." else "Could not add service area; check the code." }
                                    }
                                },
                                onOpenSummary = { navigate(Screen.TOWER_SUMMARY) },
                                feedback = operationMessage
                            )
                        }

                        Screen.FLOORS -> item {
                            FloorSelectionScreen(
                                parentLabel = activeParentLabel,
                                floors = floors,
                                activeFloorId = activeFloorId,
                                arabic = arabic,
                                onSelect = { floor ->
                                    saveState({ it.copy(activeFloorId = floor.id, activeApartmentId = null) }) { navigate(Screen.APARTMENTS) }
                                },
                                onAdd = { code, displayName ->
                                    if (activeParentId != null) scope.launch {
                                        runCatching {
                                            repository.addFloor(FloorEntity(
                                                uid(),
                                                if (activeParentType == "TOWER") activeParentId else null,
                                                if (activeParentType == "SERVICE_AREA") activeParentId else null,
                                                code.trim().uppercase(),
                                                displayName.trim()
                                            ))
                                        }.onSuccess { operationMessage = if (arabic) "تمت إضافة الطابق" else "Floor added" }
                                            .onFailure { operationMessage = if (arabic) "تعذرت الإضافة؛ تحقق من عدم تكرار الرمز." else "Could not add floor; check for a duplicate code." }
                                    }
                                },
                                feedback = operationMessage
                            )
                        }

                        Screen.APARTMENTS -> item {
                            ApartmentSelectionScreen(
                                floorName = floors.firstOrNull { it.id == activeFloorId }?.displayName,
                                apartments = apartments,
                                activeApartmentId = activeApartmentId,
                                arabic = arabic,
                                onSelect = { apartment ->
                                    saveState({ it.copy(activeApartmentId = apartment.id) }) { navigate(Screen.HVAC) }
                                },
                                onAdd = { number ->
                                    if (activeFloorId != null) scope.launch {
                                        runCatching { repository.addApartment(ApartmentEntity(uid(), activeFloorId, number.trim())) }
                                            .onSuccess { operationMessage = if (arabic) "تمت إضافة الشقة" else "Apartment added" }
                                            .onFailure { operationMessage = if (arabic) "تعذرت الإضافة؛ تحقق من رقم الشقة." else "Could not add apartment; check the unit number." }
                                    }
                                },
                                feedback = operationMessage
                            )
                        }

                        Screen.HVAC -> item {
                            ApartmentHvacWorksScreen(
                                apartmentLabel = activeApartmentLabel,
                                apartmentSelected = activeApartmentId != null,
                                tasks = tasks,
                                arabic = arabic,
                                feedback = operationMessage,
                                onAddTask = { title ->
                                    val apartmentId = activeApartmentId
                                    if (apartmentId != null) scope.launch {
                                        runCatching {
                                            repository.addTask(HvacWorkTaskEntity(uid(), apartmentId, title.trim(), title.trim().uppercase().replace(" ", "_"), scheduledDate = today))
                                        }.onSuccess { operationMessage = if (arabic) "تمت إضافة العمل: $title" else "Added task: $title" }
                                            .onFailure { operationMessage = if (arabic) "تعذرت الإضافة؛ تحقق من عدم تكرار العمل." else "Could not add task; check for a duplicate." }
                                    }
                                },
                                onAdvance = { task ->
                                    scope.launch {
                                        runCatching { repository.updateTaskStatus(task.id, HvacTaskStatus.next(task.status)) }
                                            .onFailure { operationMessage = if (arabic) "تعذر تحديث حالة العمل." else "Could not update task status." }
                                    }
                                }
                            )
                        }

                        Screen.ATTENDANCE -> item {
                            AttendanceScreen(
                                workers = workers,
                                attendance = attendance,
                                arabic = arabic,
                                feedback = operationMessage,
                                tasks = tasks,
                                workerWorkLog = workerWorkLog,
                                siteSelected = activeSiteId != null,
                                onAssignTask = { task, workerId ->
                                    if (activeSiteId != null) scope.launch {
                                        runCatching { repository.assignTaskToWorker(task.id, workerId, activeSiteId) }
                                            .onSuccess { operationMessage = if (arabic) "تم إسناد المهمة للعامل" else "Task assigned to worker" }
                                            .onFailure { operationMessage = if (arabic) "تعذر إسناد المهمة: ${it.message}" else "Task assignment failed: ${it.message}" }
                                    }
                                },
                                onUnassignTask = { task, workerId ->
                                    if (activeSiteId != null) scope.launch {
                                        runCatching { repository.unassignTask(task.id, workerId, activeSiteId) }
                                            .onSuccess { operationMessage = if (arabic) "تم إلغاء إسناد المهمة" else "Task unassigned" }
                                            .onFailure { operationMessage = if (arabic) "تعذر إلغاء الإسناد: ${it.message}" else "Could not remove task assignment: ${it.message}" }
                                    }
                                },
                                onAddWorker = { name, code ->
                                    if (activeSiteId != null) scope.launch {
                                        runCatching { repository.addWorker(WorkerEntity(uid(), activeSiteId, code.trim().uppercase(), name.trim())) }
                                            .onSuccess { operationMessage = if (arabic) "تم حفظ العامل" else "Worker saved" }
                                            .onFailure { operationMessage = if (arabic) "تعذر الحفظ: ${it.message ?: "خطأ غير معروف"}" else "Save failed: ${it.message ?: "Unknown error"}" }
                                    }
                                },
                                onMark = { worker, status ->
                                    if (activeSiteId != null) scope.launch {
                                        runCatching {
                                            if (attendance.any { it.workerId == worker.id }) repository.updateAttendanceStatus(worker.id, today, status)
                                            else {
                                                repository.addAttendance(AttendanceRecordEntity(uid(), worker.id, activeSiteId, today, status))
                                                0
                                            }
                                        }.onSuccess { affectedAssignments ->
                                            operationMessage = if (affectedAssignments > 0) {
                                                if (arabic) "تم تحديث الحضور، لكن العامل لديه $affectedAssignments مهام غير مكتملة مسندة إليه. لم تُحذف الإسنادات تلقائياً؛ راجعها قبل متابعة العمل."
                                                else "Attendance updated. This worker still has $affectedAssignments unfinished assigned task(s). Assignments were retained; review them before continuing."
                                            } else {
                                                if (arabic) "تم تحديث الحضور" else "Attendance updated"
                                            }
                                        }.onFailure { operationMessage = if (arabic) "تعذر تحديث الحضور" else "Attendance update failed" }
                                    }
                                }
                            )
                        }
                        Screen.TOWER_SUMMARY -> item {
                            TowerSummaryScreen(towerSummaries, activeSiteName, arabic)
                        }
                        Screen.REPORTS -> item {
                            DailyReportScreen(workers, attendance, tasks, arabic)
                        }
                        Screen.IMPORT -> item {
                            ImportStatusScreen(
                                siteName = activeSiteName,
                                siteCount = sites.size,
                                towerCount = towers.size,
                                serviceAreaCount = serviceAreas.size,
                                floorCount = floors.size,
                                apartmentCount = apartments.size,
                                arabic = arabic
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    stats: DashboardStats,
    activeSiteName: String?,
    activeContextLabel: String,
    towers: List<TowerEntity>,
    activeApartmentLabel: String?,
    tasks: List<HvacWorkTaskEntity>,
    arabic: Boolean,
    onOpen: (Screen) -> Unit,
    onAdvanceTask: (HvacWorkTaskEntity) -> Unit
) {
    val apartmentProgress = TaskProgress.from(tasks)
    val dateLabel = remember(arabic) {
        val locale = if (arabic) Locale("ar") else Locale.ENGLISH
        LocalDate.now().format(DateTimeFormatter.ofPattern(if (arabic) "EEEE، dd MMMM" else "EEE, dd MMM", locale))
    }
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (arabic) "لوحة متابعة الموقع" else "SITE OVERVIEW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(if (arabic) "ملخص اليوم" else "Today's overview", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text(dateLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Card(
            modifier = Modifier.fillMaxWidth().clickable { onOpen(Screen.SITE) },
            shape = SiteLeadCardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (arabic) "الموقع النشط" else "ACTIVE SITE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f))
                        Text(activeSiteName ?: if (arabic) "اختر موقعاً للبدء" else "Select a site to get started", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Default.Business, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(30.dp))
                }
                Text(activeContextLabel.ifBlank { if (arabic) "حدد البرج والطابق والشقة لعرض تفاصيل التنفيذ." else "Select a tower, floor and apartment to view field progress." }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { onOpen(Screen.SITE) }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary)) {
                        Text(if (arabic) "تغيير الموقع" else "Change site")
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
        SectionHeading(if (arabic) "مؤشرات الموقع" else "Site metrics", if (arabic) "أرقام محسوبة من بيانات المشروع المحفوظة" else "Calculated from persisted project records")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(if (arabic) "الأبراج" else "Towers", stats.towerCount.toString(), Icons.Default.Business, Modifier.weight(1f))
            MetricCard(if (arabic) "الشقق" else "Apartments", stats.apartmentCount.toString(), Icons.Default.Apartment, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(if (arabic) "حضور اليوم" else "Present today", stats.workersPresentToday.toString(), Icons.Default.Groups, Modifier.weight(1f))
            MetricCard(if (arabic) "المهام المكتملة" else "Completed tasks", stats.completedTaskCount.toString() + "/" + stats.totalTaskCount, Icons.Default.AssignmentTurnedIn, Modifier.weight(1f))
        }
        SiteLeadSectionCard(if (arabic) "إنجاز الموقع" else "Overall site progress", if (arabic) "جميع مهام HVAC ضمن الموقع النشط" else "All HVAC tasks across the active site") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (arabic) "نسبة الإنجاز" else "Completion", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text(stats.progressPercent.toString() + "%", style = MaterialTheme.typography.headlineSmall.copy(fontFamily = SiteLeadNumberFont), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = stats.progressPercent / 100f, modifier = Modifier.fillMaxWidth().height(9.dp))
            Text(stats.completedTaskCount.toString() + (if (arabic) " من " else " of ") + stats.totalTaskCount + (if (arabic) " مهمة مكتملة" else " tasks completed"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SiteLeadSectionCard(if (arabic) "إجراءات الموقع" else "Site operations", if (arabic) "الوصول السريع إلى أهم مهام المشرف" else "Quick access to the supervisor's daily workflow") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DashboardActionCard(if (arabic) "الحضور والعمال" else "Attendance", Icons.Default.Groups, Modifier.weight(1f)) { onOpen(Screen.ATTENDANCE) }
                DashboardActionCard(if (arabic) "التقرير اليومي" else "Daily report", Icons.Default.AssignmentTurnedIn, Modifier.weight(1f)) { onOpen(Screen.REPORTS) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DashboardActionCard(if (arabic) "الأبراج والخدمات" else "Towers", Icons.Default.Apartment, Modifier.weight(1f)) { onOpen(Screen.TOWERS) }
                DashboardActionCard(if (arabic) "استيراد Excel" else "Excel import", Icons.Default.TableChart, Modifier.weight(1f)) { onOpen(Screen.IMPORT) }
            }
        }
        SiteLeadSectionCard(if (arabic) "تقدم الشقة المحددة" else "Selected apartment progress", if (arabic) "الشقة " + (activeApartmentLabel ?: "—") else "Apartment " + (activeApartmentLabel ?: "—")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (arabic) "الأعمال المكتملة" else "Completed work", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text(apartmentProgress.percent.toString() + "%", style = MaterialTheme.typography.titleLarge.copy(fontFamily = SiteLeadNumberFont), color = MaterialTheme.colorScheme.primary)
            }
            LinearProgressIndicator(progress = apartmentProgress.percent / 100f, modifier = Modifier.fillMaxWidth().height(8.dp))
            Text(apartmentProgress.completed.toString() + " / " + apartmentProgress.total, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (tasks.isEmpty()) SiteLeadEmptyState(if (arabic) "لا توجد أعمال مسجلة" else "No work packages yet", if (arabic) "افتح أعمال HVAC وأضف حزم العمل للشقة." else "Open HVAC works to add work packages for this apartment.")
            else tasks.forEach { task -> TaskRow(task, arabic) { onAdvanceTask(task) } }
            OutlinedButton(onClick = { onOpen(Screen.HVAC) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (arabic) "فتح أعمال الشقة" else "Open apartment work") }
        }
        SiteLeadSectionCard(if (arabic) "أبراج الموقع" else "Site towers", (if (arabic) "الأبراج المسجلة: " else "Registered towers: ") + towers.size) {
            if (towers.isEmpty()) SiteLeadEmptyState(if (arabic) "لا توجد أبراج" else "No towers added", if (arabic) "اختر موقعاً وأضف الأبراج ومناطق الخدمات." else "Select a site and add towers or service areas.")
            towers.take(5).forEach { tower -> SelectRow(tower.name + " · " + tower.code, false) { onOpen(Screen.TOWERS) } }
            OutlinedButton(onClick = { onOpen(Screen.TOWERS) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (arabic) "إدارة الأبراج" else "Manage towers") }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.heightIn(min = 104.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = SiteLeadNumberFont),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DashboardActionCard(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.heightIn(min = 88.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun EmptyState(title: String, description: String, action: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) { Text(action) }
        }
    }
}

@Composable
private fun SelectRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Icon(
                if (selected) Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ContextLine(label: String, value: String) {
    Text("$label: $value", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun QuickChips(values: List<String>, onPick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        values.chunked(2).forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                line.forEach { value ->
                    AssistChip(
                        onClick = { onPick(value) },
                        label = { Text(value) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    )
                }
                if (line.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EntryCard(
    title: String,
    first: String,
    onFirst: (String) -> Unit,
    second: String,
    onSecond: (String) -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(first, onFirst, Modifier.fillMaxWidth(), label = { Text("Name") }, singleLine = true)
            OutlinedTextField(second, onSecond, Modifier.fillMaxWidth(), label = { Text("Code") }, singleLine = true)
            Button(
                onClick = onSave,
                enabled = first.isNotBlank() && second.isNotBlank(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Save") }
        }
    }
}

@Composable
internal fun TaskRow(task: HvacWorkTaskEntity, arabic: Boolean = false, onAdvance: () -> Unit) {
    val (label, tint, container) = when (task.status) {
        HvacTaskStatus.PENDING -> Triple(if (arabic) "لم يبدأ" else "Not Started", MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
        HvacTaskStatus.IN_PROGRESS -> Triple(if (arabic) "قيد التنفيذ" else "In Progress", MaterialTheme.colorScheme.onPrimaryContainer, MaterialTheme.colorScheme.primaryContainer)
        HvacTaskStatus.ON_HOLD -> Triple(if (arabic) "متوقف" else "On Hold", MaterialTheme.colorScheme.onTertiaryContainer, MaterialTheme.colorScheme.tertiaryContainer)
        HvacTaskStatus.COMPLETED -> Triple(if (arabic) "مكتمل" else "Completed", MaterialTheme.colorScheme.onSecondaryContainer, MaterialTheme.colorScheme.secondaryContainer)
        else -> Triple(task.status, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium)
                Surface(color = container, shape = RoundedCornerShape(999.dp)) {
                    Text(label, Modifier.padding(horizontal = 12.dp, vertical = 5.dp), color = tint, style = MaterialTheme.typography.labelMedium)
                }
            }
            Button(onClick = onAdvance, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (task.status == HvacTaskStatus.COMPLETED) { if (arabic) "إعادة فتح" else "Reopen" } else { if (arabic) "التالي" else "Next" })
            }
        }
    }
}

@Composable
private fun InfoPanel(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
