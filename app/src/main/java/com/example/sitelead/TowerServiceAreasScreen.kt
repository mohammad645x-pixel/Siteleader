package com.example.sitelead

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.TowerEntity
import com.example.sitelead.data.ServiceAreaEntity

@Composable
internal fun TowerServiceAreasScreen(
    siteName: String?, towers: List<TowerEntity>, serviceAreas: List<ServiceAreaEntity>, activeParentId: String?, arabic: Boolean,
    onSelectTower: (TowerEntity) -> Unit, onSelectServiceArea: (ServiceAreaEntity) -> Unit,
    onAddTower: (String,String) -> Unit, onAddServiceArea: (String,String) -> Unit, onOpenSummary: () -> Unit, feedback: String?
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SiteLeadSection(if (arabic) "الأبراج ومناطق الخدمات" else "Towers & Service Areas", "${if (arabic) "الموقع النشط" else "Active site"}: ${siteName ?: "—"}")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { TextButton(onClick = onOpenSummary) { Text(if (arabic) "ملخص الأبراج" else "Tower Summary") } }
        SiteLeadSection(if (arabic) "الأبراج" else "Towers")
        if (towers.isEmpty()) Text(if (arabic) "لا توجد أبراج في الموقع الحالي." else "No towers in the active site.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        towers.forEach { tower -> SiteLeadSelectCard(tower.name, tower.code, activeParentId == tower.id, arabic) { onSelectTower(tower) } }
        SiteLeadEntryCard(if (arabic) "إضافة برج" else "Add Tower", if (arabic) "اسم البرج" else "Tower name", if (arabic) "رمز البرج" else "Tower code", arabic, onAddTower)
        HorizontalDivider()
        SiteLeadSection(if (arabic) "مناطق الخدمات" else "Service Areas")
        if (serviceAreas.isEmpty()) Text(if (arabic) "لا توجد مناطق خدمات في الموقع الحالي." else "No service areas in the active site.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        serviceAreas.forEach { area -> SiteLeadSelectCard(area.name, area.code, activeParentId == area.id, arabic) { onSelectServiceArea(area) } }
        SiteLeadEntryCard(if (arabic) "إضافة منطقة خدمات" else "Add Service Area", if (arabic) "اسم المنطقة" else "Area name", if (arabic) "رمز المنطقة" else "Area code", arabic, onAddServiceArea)
        SiteLeadFeedback(feedback)
    }
}
