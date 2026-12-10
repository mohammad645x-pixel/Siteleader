package com.example.sitelead

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sitelead.dashboard.DashboardStats
import com.example.sitelead.data.SiteleaderRepository
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as SiteleaderApplication).repository
        setContent { FieldApp(repository) }
    }
}

private enum class FieldScreen(val icon: androidx.compose.ui.graphics.vector.ImageVector, val en: String, val ar: String) {
    DASHBOARD(Icons.Default.Dashboard, "Dashboard", "لوحة التحكم"),
    ATTENDANCE(Icons.Default.Groups, "Attendance & Work Log", "الحضور وسجل العمل"),
    REPORTS(Icons.Default.Assignment, "Daily Report", "التقرير اليومي"),
    IMPORT(Icons.Default.FileUpload, "Excel Import", "استيراد Excel"),
    SITE(Icons.Default.LocationOn, "Site Selection", "اختيار الموقع"),
    TOWERS(Icons.Default.Apartment, "Towers & Service Areas", "الأبراج ومناطق الخدمات"),
    FLOORS(Icons.Default.Layers, "Floor Selection", "اختيار الطابق"),
    APARTMENTS(Icons.Default.HomeWork, "Apartment Selection", "اختيار الشقة"),
    HVAC(Icons.Default.Build, "Apartment HVAC Works", "أعمال HVAC داخل الشقة")
}

private val Blue = Color(0xFF2457D6)
private val LightBg = Color(0xFFF3F6FB)
private val DarkBg = Color(0xFF0D1420)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FieldApp(repository: SiteleaderRepository) {
    var dark by remember { mutableStateOf(false) }
    var arabic by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf(FieldScreen.DASHBOARD) }
    val today = remember { LocalDate.now().toEpochDay() }
    val dashboardStats by repository.observeDashboard(today).collectAsState(initial = DashboardStats())
    val colors = if (dark) darkColorScheme(
        primary = Color(0xFF78A4FF), background = DarkBg, surface = Color(0xFF172235),
        onSurface = Color(0xFFEAF0FA), onBackground = Color(0xFFEAF0FA)
    ) else lightColorScheme(
        primary = Blue, background = LightBg, surface = Color.White,
        onSurface = Color(0xFF172033), onBackground = Color(0xFF172033)
    )

    CompositionLocalProvider(LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        MaterialTheme(colorScheme = colors) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            if (current != FieldScreen.DASHBOARD) {
                                IconButton(onClick = { current = FieldScreen.DASHBOARD }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (arabic) "رجوع" else "Back")
                                }
                            }
                        },
                        title = {
                            Column {
                                Text(if (arabic) "متابعة الموقع" else "Field Operations", fontWeight = FontWeight.Bold)
                                Text("Build #${BuildConfig.BUILD_NUMBER}  •  v${BuildConfig.VERSION_NAME}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                        actions = {
                            IconButton(onClick = { arabic = !arabic }) { Text(if (arabic) "EN" else "ع") }
                            IconButton(onClick = { dark = !dark }) {
                                Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Toggle theme")
                            }
                        }
                    )
                }
            ) { padding ->
                FieldScreenContent(
                    screen = current,
                    arabic = arabic,
                    dashboardStats = dashboardStats,
                    onOpen = { current = it },
                    modifier = Modifier.fillMaxSize().padding(padding)
                )
            }
        }
    }
}

@Composable
private fun FieldScreenContent(
    screen: FieldScreen,
    arabic: Boolean,
    dashboardStats: DashboardStats,
    onOpen: (FieldScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val title = if (arabic) screen.ar else screen.en
    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                if (arabic) "واجهة تأسيسية — سيتم ربط البيانات والعمليات في المراحل التالية." else "Foundation UI — persisted workflows will be connected in the next delivery stages.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        when (screen) {
            FieldScreen.DASHBOARD -> {
                item { MetricGrid(arabic, dashboardStats) }
                item { SectionHeading(if (arabic) "مسارات العمل" else "Workflows") }
                items(FieldScreen.entries.filter { it != FieldScreen.DASHBOARD }) { destination ->
                    DestinationCard(destination, arabic) { onOpen(destination) }
                }
            }
            FieldScreen.ATTENDANCE -> {
                item { InfoCard(if (arabic) "الحضور اليومي" else "Today's attendance", if (arabic) "سيظهر العمال وحالات PRESENT / ABSENT / LEAVE هنا." else "Worker roster and PRESENT / ABSENT / LEAVE controls will be implemented in the attendance stage.") }
                item { InfoCard(if (arabic) "سجل العمل" else "Work log", if (arabic) "سجل الإسناد والنقل محفوظ حسب العامل والتاريخ." else "Assignment and move history will be recorded per worker and date.") }
            }
            FieldScreen.REPORTS -> item { InfoCard(if (arabic) "التقرير اليومي" else "Daily progress report", if (arabic) "سيُبنى التقرير من الأعمال المحفوظة والحضور الفعلي." else "Reports will be generated from persisted work and eligible attendance records.") }
            FieldScreen.IMPORT -> item { InfoCard(if (arabic) "استيراد هيكل المشروع" else "Import project structure", if (arabic) "المواقع والأبراج ومناطق الخدمات والطوابق والشقق والمعدات والعمال." else "Sites, towers, service areas, floors, apartments, equipment and workers.") }
            FieldScreen.SITE -> item { InfoCard(if (arabic) "الموقع والمشرف" else "Site & supervisor", if (arabic) "اختيار المشروع النشط وبيانات المشرف." else "Choose the active project and supervisor profile.") }
            FieldScreen.TOWERS -> item { InfoCard(if (arabic) "الأبراج ومناطق الخدمات" else "Towers & service areas", if (arabic) "تنقل هرمي واضح بين الأبراج ومناطق الخدمات." else "Navigate towers and shared service areas.") }
            FieldScreen.FLOORS -> item { InfoCard(if (arabic) "الطوابق" else "Floors", if (arabic) "اختيار الطابق مع مرشحات حالة العمل." else "Select floors with work-status filters.") }
            FieldScreen.APARTMENTS -> item { InfoCard(if (arabic) "الشقق" else "Apartments", if (arabic) "عرض الشقق حسب الطابق وحالة الإنجاز." else "Browse apartments by floor and progress status.") }
            FieldScreen.HVAC -> item { InfoCard(if (arabic) "حزم أعمال HVAC" else "HVAC work packages", if (arabic) "توزيع سريع، حالات HOLD مع سبب إلزامي، وComplete يحرر العمال." else "Quick assignment, mandatory HOLD reason, and worker release on Complete.") }
        }
    }
}

@Composable
private fun MetricGrid(arabic: Boolean, stats: DashboardStats) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(if (arabic) "الأبراج" else "Towers", stats.towerCount.toString(), Modifier.weight(1f))
            MetricCard(if (arabic) "الشقق" else "Apartments", stats.apartmentCount.toString(), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(if (arabic) "عمال اليوم" else "Workers today", stats.workersPresentToday.toString(), Modifier.weight(1f))
            MetricCard(if (arabic) "إنجاز اليوم" else "Daily progress", "${stats.progressPercent}%", Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun DestinationCard(screen: FieldScreen, arabic: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(screen.icon, null, tint = MaterialTheme.colorScheme.primary) }
            }
            Spacer(Modifier.width(12.dp))
            Text(if (arabic) screen.ar else screen.en, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun InfoCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Build #${BuildConfig.BUILD_NUMBER}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}
