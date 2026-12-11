package com.example.sitelead

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.TowerSummaryRow
import com.example.sitelead.ui.theme.SiteLeadCardShape
import com.example.sitelead.ui.theme.SiteLeadNumberFont

@Composable
internal fun TowerSummaryScreen(
    summaries: List<TowerSummaryRow>,
    siteName: String?,
    arabic: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            if (arabic) "ملخص الأبراج" else "Tower Summary",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            "${if (arabic) "الموقع" else "Site"}: ${siteName ?: "—"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (summaries.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    if (arabic) "لا توجد أبراج لعرض ملخصها في الموقع النشط." else "There are no towers to summarize for the active site.",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            summaries.forEach { tower ->
                val progress = if (tower.taskCount == 0) 0f else tower.completedTaskCount.toFloat() / tower.taskCount
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(tower.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(tower.code, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                "${tower.completedTaskCount}/${tower.taskCount}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = SiteLeadNumberFont),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = progress,
                            modifier = Modifier.fillMaxWidth().height(7.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SummaryValue(if (arabic) "الطوابق" else "Floors", tower.floorCount, Modifier.weight(1f))
                            SummaryValue(if (arabic) "الشقق" else "Apartments", tower.apartmentCount, Modifier.weight(1f))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SummaryValue(if (arabic) "المهام" else "Tasks", tower.taskCount, Modifier.weight(1f))
                            SummaryValue(if (arabic) "مكتملة" else "Completed", tower.completedTaskCount, Modifier.weight(1f))
                            SummaryValue(if (arabic) "متوقفة" else "On hold", tower.onHoldTaskCount, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = SiteLeadCardShape
        ) {
            Text(
                if (arabic) "الأرقام أعلاه محسوبة مباشرة من سجلات Room. تصدير Excel غير متاح حالياً؛ لا يتم إنشاء ملف أو الادعاء بتصديره." else "All figures above are calculated from live Room records. Excel export is not available yet; no file is generated or represented as exported.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SummaryValue(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.toString(), style = MaterialTheme.typography.titleMedium.copy(fontFamily = SiteLeadNumberFont), fontWeight = FontWeight.SemiBold)
    }
}
