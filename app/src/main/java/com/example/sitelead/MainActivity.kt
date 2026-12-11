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
        setContent { FieldApp(repository) }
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
    IMPORT("Excel Import", "استيراد Excel")
}

private fun uid() = UUID.randomUUID().toString()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FieldApp(repository: SiteleaderRepository) {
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
    var arabic by remember { mutableStateOf(false) }
    var dark by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now().toEpochDay() }

    val stats by repository.observeDashboard(today).collectAsState(initial = DashboardStats())
    val sites by repository.observeSites().collectAsState(initial = emptyList())
    val appState by repository.observeAppState().collectAsState(initial = null)
    val activeSiteId = appState?.activeSiteId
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
    val activeParentLabel = when (activeParentType) {
        "TOWER" -> towers.firstOrNull { it.id == activeParentId }?.let { "${it.name} • ${it.code}" }
        "SERVICE_AREA" -> serviceAreas.firstOrNull { it.id == activeParentId }?.let { "${it.name} • ${it.code}" }
        else -> null
    }

    fun saveState(change: (AppStateEntity) -> AppStateEntity) {
        scope.launch { repository.saveAppState(change(appState ?: AppStateEntity())) }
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
                                Text("SiteLead", fontWeight = FontWeight.Bold)
                                Text(
                                    "Build #${BuildConfig.BUILD_NUMBER} • v${BuildConfig.VERSION_NAME}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        actions = {
                            TextButton(onClick = { arabic = !arabic }) {
                                Text(if (arabic) "EN" else "عربي")
                            }
                            IconButton(onClick = { dark = !dark }) {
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

                        Screen.SITE -> {
                            item {
                                SectionHeading(if (arabic) "المواقع النشطة" else "Active Sites")
                                Text(
                                    if (arabic) "اختر موقعاً لمتابعة الأبراج ومناطق الخدمات."
                                    else "Choose a site to manage its towers and service areas.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(sites, key = { it.id }) { site ->
                                SelectRow(
                                    label = "${site.name} • ${site.code}",
                                    selected = activeSiteId == site.id
                                ) {
                                    saveState {
                                        it.copy(
                                            activeSiteId = site.id,
                                            activeParentId = null,
                                            activeParentType = null,
                                            activeFloorId = null,
                                            activeApartmentId = null
                                        )
                                    }
                                    navigate(Screen.TOWERS)
                                }
                            }
                            item {
                                var name by remember { mutableStateOf("") }
                                var code by remember { mutableStateOf("") }
                                EntryCard("Add site", name, { name = it }, code, { code = it }) {
                                    if (name.isNotBlank() && code.isNotBlank()) scope.launch {
                                        repository.addSite(SiteEntity(uid(), name.trim(), code.trim().uppercase()))
                                        name = ""
                                        code = ""
                                    }
                                }
                            }
                        }

                        Screen.TOWERS -> {
                            item {
                                ContextLine(
                                    if (arabic) "الموقع الحالي" else "Active site",
                                    activeSiteName ?: "—"
                                )
                                SectionHeading(if (arabic) "الأبراج" else "Towers")
                            }
                            items(towers, key = { it.id }) { tower ->
                                SelectRow("${tower.name} • ${tower.code}", activeParentId == tower.id) {
                                    saveState {
                                        it.copy(
                                            activeParentId = tower.id,
                                            activeParentType = "TOWER",
                                            activeFloorId = null,
                                            activeApartmentId = null
                                        )
                                    }
                                    navigate(Screen.FLOORS)
                                }
                            }
                            item { SectionHeading(if (arabic) "مناطق الخدمات" else "Service Areas") }
                            items(serviceAreas, key = { it.id }) { area ->
                                SelectRow("${area.name} • ${area.code}", activeParentId == area.id) {
                                    saveState {
                                        it.copy(
                                            activeParentId = area.id,
                                            activeParentType = "SERVICE_AREA",
                                            activeFloorId = null,
                                            activeApartmentId = null
                                        )
                                    }
                                    navigate(Screen.FLOORS)
                                }
                            }
                            item {
                                var name by remember { mutableStateOf("") }
                                var code by remember { mutableStateOf("") }
                                EntryCard("Add tower", name, { name = it }, code, { code = it }) {
                                    if (activeSiteId != null && name.isNotBlank() && code.isNotBlank()) scope.launch {
                                        repository.addTower(TowerEntity(uid(), activeSiteId, name.trim(), code.trim().uppercase()))
                                        name = ""
                                        code = ""
                                    }
                                }
                            }
                            item {
                                var name by remember { mutableStateOf("") }
                                var code by remember { mutableStateOf("") }
                                EntryCard("Add service area", name, { name = it }, code, { code = it }) {
                                    if (activeSiteId != null && name.isNotBlank() && code.isNotBlank()) scope.launch {
                                        repository.addServiceArea(ServiceAreaEntity(uid(), activeSiteId, name.trim(), code.trim().uppercase()))
                                        name = ""
                                        code = ""
                                    }
                                }
                            }
                        }

                        Screen.FLOORS -> {
                            item {
                                ContextLine(if (arabic) "البرج / منطقة الخدمات المحددة" else "Selected parent", activeParentLabel ?: if (activeParentId == null) "—" else if (arabic) "جارٍ تحميل الاسم..." else "Loading name…")
                                SectionHeading(if (arabic) "الطوابق" else "Floors")
                            }
                            items(floors, key = { it.id }) { floor ->
                                SelectRow("${floor.displayName} • ${floor.floorCode}", activeFloorId == floor.id) {
                                    saveState { it.copy(activeFloorId = floor.id, activeApartmentId = null) }
                                    navigate(Screen.APARTMENTS)
                                }
                            }
                            item {
                                SectionHeading(if (arabic) "إضافة سريعة" else "Quick floor presets")
                                QuickChips(listOf("GF", "P1", "F1", "F2")) { code ->
                                    if (activeParentId != null) scope.launch {
                                        repository.addFloor(
                                            FloorEntity(
                                                uid(),
                                                if (activeParentType == "TOWER") activeParentId else null,
                                                if (activeParentType == "SERVICE_AREA") activeParentId else null,
                                                code,
                                                when (code) {
                                                    "GF" -> "Ground Floor"
                                                    "P1" -> "Podium 1"
                                                    else -> "Floor $code"
                                                }
                                            )
                                        )
                                    }
                                }
                            }
                            item {
                                var custom by remember { mutableStateOf("") }
                                OutlinedTextField(
                                    custom, { custom = it }, Modifier.fillMaxWidth(),
                                    label = { Text("Custom floor code") }, singleLine = true
                                )
                                Button(
                                    onClick = {
                                        if (activeParentId != null && custom.isNotBlank()) scope.launch {
                                            repository.addFloor(
                                                FloorEntity(
                                                    uid(),
                                                    if (activeParentType == "TOWER") activeParentId else null,
                                                    if (activeParentType == "SERVICE_AREA") activeParentId else null,
                                                    custom.trim().uppercase(),
                                                    custom.trim()
                                                )
                                            )
                                            custom = ""
                                        }
                                    },
                                    enabled = activeParentId != null && custom.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) { Text("Add floor") }
                            }
                        }

                        Screen.APARTMENTS -> {
                            item {
                                ContextLine(
                                    if (arabic) "الطابق المحدد" else "Selected floor",
                                    floors.firstOrNull { it.id == activeFloorId }?.displayName ?: "—"
                                )
                                SectionHeading(if (arabic) "الشقق" else "Apartments")
                            }
                            items(apartments, key = { it.id }) { apartment ->
                                SelectRow("Apartment ${apartment.unitNumber}", activeApartmentId == apartment.id) {
                                    saveState { it.copy(activeApartmentId = apartment.id) }
                                    navigate(Screen.HVAC)
                                }
                            }
                            item {
                                var number by remember { mutableStateOf("") }
                                OutlinedTextField(
                                    number, { number = it }, Modifier.fillMaxWidth(),
                                    label = { Text("Apartment number") }, singleLine = true
                                )
                                Button(
                                    onClick = {
                                        if (activeFloorId != null && number.isNotBlank()) scope.launch {
                                            repository.addApartment(ApartmentEntity(uid(), activeFloorId, number.trim()))
                                            number = ""
                                        }
                                    },
                                    enabled = activeFloorId != null && number.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) { Text("Add apartment") }
                            }
                        }

                        Screen.HVAC -> {
                            item {
                                ContextLine(
                                    if (arabic) "الشقة النشطة" else "Active apartment",
                                    activeApartmentLabel ?: if (activeApartmentId == null) "—" else if (arabic) "جارٍ تحميل الشقة..." else "Loading apartment…"
                                )
                                SectionHeading(if (arabic) "أعمال HVAC" else "HVAC works")
                                QuickChips(listOf("FCU", "Chilled Water Piping", "Valve Package", "Testing")) { title ->
                                    if (activeApartmentId == null) {
                                        operationMessage = if (arabic) "اختر شقة أولاً قبل إضافة العمل." else "Select an apartment before adding work."
                                    } else scope.launch {
                                        runCatching {
                                            repository.addTask(HvacWorkTaskEntity(
                                                uid(), activeApartmentId, title,
                                                title.uppercase().replace(" ", "_"),
                                                scheduledDate = today
                                            ))
                                        }.onSuccess {
                                            operationMessage = if (arabic) "تمت إضافة: $title" else "Added: $title"
                                        }.onFailure {
                                            operationMessage = if (arabic) "تعذرت الإضافة؛ تحقق من عدم تكرار العمل." else "Could not add task; check for a duplicate."
                                        }
                                    }
                                }
                                if (!operationMessage.isNullOrBlank()) {
                                    Text(operationMessage!!, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            item {
                                var custom by remember { mutableStateOf("") }
                                OutlinedTextField(
                                    custom, { custom = it }, Modifier.fillMaxWidth(),
                                    label = { Text(if (arabic) "اسم العمل المخصص" else "Custom task") }, singleLine = true
                                )
                                Button(
                                    onClick = {
                                        if (activeApartmentId != null && custom.isNotBlank()) scope.launch {
                                            runCatching {
                                                repository.addTask(HvacWorkTaskEntity(
                                                    uid(), activeApartmentId, custom.trim(),
                                                    custom.trim().uppercase().replace(" ", "_"),
                                                    scheduledDate = today
                                                ))
                                            }.onSuccess {
                                                operationMessage = if (arabic) "تم حفظ العمل" else "Task saved"
                                                custom = ""
                                            }.onFailure {
                                                operationMessage = if (arabic) "تعذر الحفظ؛ تحقق من البيانات." else "Save failed; check the entered data."
                                            }
                                        }
                                    },
                                    enabled = activeApartmentId != null && custom.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) { Text(if (arabic) "إضافة العمل" else "Add task") }
                            }
                            items(tasks, key = { it.id }) { task ->
                                TaskRow(task, arabic) {
                                    scope.launch { repository.updateTaskStatus(task.id, HvacTaskStatus.next(task.status)) }
                                }
                            }
                        }

                        Screen.ATTENDANCE -> item {
                            AttendanceScreen(
                                workers = workers,
                                attendance = attendance,
                                arabic = arabic,
                                feedback = operationMessage,
                                tasks = tasks,
                                siteSelected = activeSiteId != null,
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
                                            else repository.addAttendance(AttendanceRecordEntity(uid(), worker.id, activeSiteId, today, status))
                                        }.onSuccess { operationMessage = if (arabic) "تم تحديث الحضور" else "Attendance updated" }
                                            .onFailure { operationMessage = if (arabic) "تعذر تحديث الحضور" else "Attendance update failed" }
                                    }
                                }
                            )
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
    towers: List<TowerEntity>,
    activeApartmentLabel: String?,
    tasks: List<HvacWorkTaskEntity>,
    arabic: Boolean,
    onOpen: (Screen) -> Unit,
    onAdvanceTask: (HvacWorkTaskEntity) -> Unit
) {
    val dateLabel = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.ENGLISH))
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                if (arabic) "ملخص اليوم" else "Daily Dashboard",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(dateLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Card(
            modifier = Modifier.fillMaxWidth().clickable { onOpen(Screen.SITE) },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SiteLeadColors.InfoContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = SiteLeadColors.OnInfoContainer)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(if (arabic) "الموقع النشط" else "Active Site", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        activeSiteName ?: if (arabic) "لم يتم اختيار موقع" else "No site selected",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        if (arabic) "${towers.size} أبراج متاحة" else "${towers.size} towers available",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }

        SectionHeading(if (arabic) "مؤشرات المشروع" else "Project Summary")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(if (arabic) "الأبراج" else "Towers", stats.towerCount.toString(), Icons.Default.Business, Modifier.weight(1f))
            MetricCard(if (arabic) "الشقق" else "Apartments", stats.apartmentCount.toString(), Icons.Default.Apartment, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(if (arabic) "حضور اليوم" else "Present Today", stats.workersPresentToday.toString(), Icons.Default.Groups, Modifier.weight(1f))
            MetricCard(
                if (arabic) "مهام مكتملة" else "Tasks Done",
                "${stats.completedTasksToday}/${stats.totalTasksToday}",
                Icons.Default.AssignmentTurnedIn,
                Modifier.weight(1f)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (arabic) "إنجاز اليوم" else "Today's Progress",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${stats.progressPercent}%",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = SiteLeadNumberFont),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = stats.progressPercent / 100f,
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = SiteLeadColors.Primary,
                    trackColor = SiteLeadColors.SurfaceHigh
                )
                Text(
                    if (stats.totalTasksToday == 0) {
                        if (arabic) "لا توجد مهام مجدولة لهذا اليوم" else "No tasks scheduled for today"
                    } else {
                        if (arabic) "${stats.completedTasksToday} من ${stats.totalTasksToday} مهام مكتملة"
                        else "${stats.completedTasksToday} of ${stats.totalTasksToday} scheduled tasks completed"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        SectionHeading(if (arabic) "إجراءات سريعة" else "Quick Actions")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardActionCard(
                if (arabic) "المواقع" else "Sites",
                Icons.Default.Business,
                Modifier.weight(1f)
            ) { onOpen(Screen.SITE) }
            DashboardActionCard(
                if (arabic) "الأبراج" else "Towers",
                Icons.Default.Apartment,
                Modifier.weight(1f)
            ) { onOpen(Screen.TOWERS) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardActionCard(
                if (arabic) "الطوابق" else "Floors",
                Icons.Default.Layers,
                Modifier.weight(1f)
            ) { onOpen(Screen.FLOORS) }
            DashboardActionCard(
                if (arabic) "أعمال HVAC" else "HVAC Works",
                Icons.Default.AcUnit,
                Modifier.weight(1f)
            ) { onOpen(Screen.HVAC) }
        }

        SectionHeading(if (arabic) "أبراج الموقع الحالي" else "Towers in Active Site")
        if (towers.isEmpty()) {
            EmptyState(
                if (arabic) "لا توجد أبراج بعد" else "No towers added yet",
                if (arabic) "اختر موقعاً ثم أضف الأبراج ومناطق الخدمات." else "Select a site, then add its towers and service areas.",
                if (arabic) "اختيار الموقع" else "Select Site"
            ) { onOpen(Screen.SITE) }
        } else {
            towers.take(4).forEach { tower ->
                SelectRow("${tower.name} • ${tower.code}", selected = false) { onOpen(Screen.TOWERS) }
            }
        }

        SectionHeading(
            if (arabic) "مهام الشقة المحددة" else "Selected Apartment Workflow",
            subtitle = activeApartmentLabel?.let {
                if (arabic) "الشقة $it" else "Apartment $it"
            } ?: if (arabic) "لم يتم اختيار شقة" else "No apartment selected"
        )
        if (tasks.isEmpty()) {
            EmptyState(
                if (arabic) "لا توجد مهام محفوظة" else "No saved HVAC tasks",
                if (arabic) "اختر شقة وأضف أعمال HVAC لمتابعة تقدمها." else "Choose an apartment and add HVAC work to track its progress.",
                if (arabic) "فتح أعمال HVAC" else "Open HVAC Works"
            ) { onOpen(Screen.HVAC) }
        } else {
            tasks.forEach { task -> TaskRow(task, arabic) { onAdvanceTask(task) } }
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
            Modifier.fillMaxWidth().padding(14.dp),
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
            Modifier.fillMaxWidth().padding(14.dp),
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
private fun TaskRow(task: HvacWorkTaskEntity, arabic: Boolean = false, onAdvance: () -> Unit) {
    val (label, tint, container) = when (task.status) {
        HvacTaskStatus.PENDING -> Triple(if (arabic) "لم يبدأ" else "Not Started", SiteLeadColors.OnSurfaceVariant, SiteLeadColors.SurfaceLow)
        HvacTaskStatus.IN_PROGRESS -> Triple(if (arabic) "قيد التنفيذ" else "Active", SiteLeadColors.OnInfoContainer, SiteLeadColors.InfoContainer)
        HvacTaskStatus.ON_HOLD -> Triple(if (arabic) "متوقف" else "Hold", SiteLeadColors.OnWarningContainer, SiteLeadColors.WarningContainer)
        HvacTaskStatus.COMPLETED -> Triple(if (arabic) "مكتمل" else "Done", SiteLeadColors.OnSuccessContainer, SiteLeadColors.SuccessContainer)
        else -> Triple(task.status, SiteLeadColors.OnSurfaceVariant, SiteLeadColors.SurfaceLow)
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
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium)
                Surface(color = container, shape = RoundedCornerShape(999.dp)) {
                    Text(label, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = tint, style = MaterialTheme.typography.labelMedium)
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
