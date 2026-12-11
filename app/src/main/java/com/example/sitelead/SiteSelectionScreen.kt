package com.example.sitelead

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.SiteEntity

@Composable
internal fun SiteSelectionScreen(sites: List<SiteEntity>, activeSiteId: String?, arabic: Boolean, onSelect: (SiteEntity) -> Unit, onAdd: (String,String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SiteLeadSection(if (arabic) "اختيار الموقع" else "Select Site", if (arabic) "اختر موقعاً لمتابعة الأبراج ومناطق الخدمات." else "Choose a site to manage its towers and service areas.")
        if (sites.isEmpty()) Text(if (arabic) "لا توجد مواقع محفوظة بعد." else "No sites have been added yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        sites.forEach { site -> SiteLeadSelectCard(site.name, site.code, activeSiteId == site.id, arabic) { onSelect(site) } }
        SiteLeadEntryCard(if (arabic) "إضافة موقع" else "Add Site", if (arabic) "اسم الموقع" else "Site name", if (arabic) "رمز الموقع" else "Site code", arabic, onAdd)
    }
}
