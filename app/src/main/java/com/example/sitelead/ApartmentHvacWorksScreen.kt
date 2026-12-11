package com.example.sitelead

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.HvacWorkTaskEntity

@Composable
internal fun ApartmentHvacWorksScreen(apartmentLabel: String?, apartmentSelected: Boolean, tasks: List<HvacWorkTaskEntity>, arabic: Boolean, feedback: String?, onAddTask: (String) -> Unit, onAdvance: (HvacWorkTaskEntity) -> Unit) {
    var custom by remember { mutableStateOf("") }
    val presets = listOf(
        "FCU" to "FCU",
        "Chilled Water Piping" to "تمديدات المياه المبردة",
        "Valve Package" to "مجموعة الصمامات",
        "Testing" to "الاختبارات"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SiteLeadSection(if (arabic) "أعمال HVAC داخل الشقة" else "Apartment HVAC Works", "${if (arabic) "الشقة النشطة" else "Active apartment"}: ${apartmentLabel ?: "—"}")
        if (!apartmentSelected) Text(if (arabic) "اختر شقة أولاً لإضافة الأعمال." else "Select an apartment before adding work.", color = MaterialTheme.colorScheme.error)
        SiteLeadQuickChips(presets.map { if (arabic) it.second else it.first }) { selected ->
            if (apartmentSelected) {
                val taskTitle = presets.firstOrNull { (english, arabicLabel) ->
                    selected == english || selected == arabicLabel
                }?.first ?: selected
                onAddTask(taskTitle)
            }
        }
        OutlinedTextField(custom, { custom = it }, Modifier.fillMaxWidth(), label = { Text(if (arabic) "اسم العمل المخصص" else "Custom task") }, singleLine = true)
        Button(onClick = { if (custom.isNotBlank() && apartmentSelected) { onAddTask(custom.trim()); custom = "" } }, enabled = custom.isNotBlank() && apartmentSelected, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (arabic) "إضافة العمل" else "Add Task") }
        SiteLeadFeedback(feedback)
        SiteLeadSection(if (arabic) "قائمة الأعمال" else "Work Items", if (arabic) "${tasks.size} أعمال محفوظة" else "${tasks.size} saved tasks")
        if (tasks.isEmpty()) Text(if (arabic) "لا توجد أعمال محفوظة لهذه الشقة." else "No work tasks are saved for this apartment.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        tasks.forEach { TaskRow(it, arabic) { onAdvance(it) } }
    }
}
