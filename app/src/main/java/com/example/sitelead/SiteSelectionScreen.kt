package com.example.sitelead
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.SiteEntity
@Composable
internal fun SiteSelectionScreen(sites: List<SiteEntity>, activeSiteId: String?, arabic: Boolean, onSelect: (SiteEntity) -> Unit, onAdd: (String,String) -> Unit) {
 Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
  SiteLeadPageHeader(if(arabic)"إدارة المشاريع" else "PROJECTS",if(arabic)"اختر موقع العمل" else "Choose a work site",if(arabic)"تحديد الموقع يضبط نطاق الأبراج والحضور والمهام والتقارير." else "The active site scopes towers, attendance, assignments and reporting.")
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   SiteLeadCountCard(if(arabic)"إجمالي المواقع" else "Total sites",sites.size.toString(),Modifier.weight(1f))
   SiteLeadCountCard(if(arabic)"الموقع النشط" else "Active site",if(activeSiteId==null)"—" else "1",Modifier.weight(1f),MaterialTheme.colorScheme.tertiary)
  }
  SiteLeadSectionCard(if(arabic)"المواقع المسجلة" else "Registered sites",if(arabic)"اضغط على الموقع لتفعيله وفتح هيكله." else "Select a site to activate it and open its structure.") {
   if(sites.isEmpty()) SiteLeadEmptyState(if(arabic)"لا توجد مواقع بعد" else "No sites yet",if(arabic)"أضف موقعك الأول للبدء." else "Add your first site to get started.")
   sites.forEach { site -> SiteLeadSelectCard(site.name,site.code,activeSiteId==site.id,arabic){onSelect(site)} }
  }
  SiteLeadSectionCard(if(arabic)"إنشاء موقع جديد" else "Create a new site") {
   SiteLeadEntryCard(if(arabic)"بيانات الموقع" else "Site details",if(arabic)"اسم الموقع" else "Site name",if(arabic)"رمز الموقع" else "Site code",arabic,onAdd)
  }
 }
}