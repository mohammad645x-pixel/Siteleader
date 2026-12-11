package com.example.sitelead

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.FloorEntity

@Composable
internal fun FloorSelectionScreen(parentLabel: String?, floors: List<FloorEntity>, activeFloorId: String?, arabic: Boolean, onSelect: (FloorEntity) -> Unit, onAdd: (String,String) -> Unit, feedback: String?) {
    var custom by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SiteLeadSection(if (arabic) "اختيار الطابق" else "Floor Selection", "${if (arabic) "البرج / منطقة الخدمات" else "Tower / Service Area"}: ${parentLabel ?: "—"}")
        if (floors.isEmpty()) Text(if (arabic) "لا توجد طوابق لهذا النطاق بعد." else "No floors have been added to this scope yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        floors.forEach { floor -> SiteLeadSelectCard(floor.displayName, floor.floorCode, activeFloorId == floor.id, arabic) { onSelect(floor) } }
        SiteLeadSection(if (arabic) "إضافة سريعة" else "Quick Add")
        SiteLeadQuickChips(listOf("GF", "P1", "F1", "F2")) { code ->
            val label = when (code) { "GF" -> if (arabic) "الطابق الأرضي" else "Ground Floor"; "P1" -> if (arabic) "بوديوم 1" else "Podium 1"; else -> if (arabic) "الطابق $code" else "Floor $code" }
            onAdd(code, label)
        }
        OutlinedTextField(custom, { custom = it }, Modifier.fillMaxWidth(), label = { Text(if (arabic) "رمز الطابق المخصص" else "Custom floor code") }, singleLine = true)
        Button(onClick = { if (custom.isNotBlank()) { onAdd(custom.trim(), if (arabic) "الطابق ${custom.trim()}" else "Floor ${custom.trim()}"); custom = "" } }, enabled = custom.isNotBlank(), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (arabic) "إضافة الطابق" else "Add Floor") }
        SiteLeadFeedback(feedback)
    }
}
