package com.example.sitelead
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.SiteEntity
@Composable
internal fun SiteSelectionScreen(sites:List<SiteEntity>,activeSiteId:String?,arabic:Boolean,onSelect:(SiteEntity)->Unit,onAdd:(String,String)->Unit) {
 Column(verticalArrangement=Arrangement.spacedBy(14.dp)) {
  SiteLeadPageHeader(if(arabic)"المشاريع" else "PROJECTS",if(arabic)"اختر موقع العمل" else "Choose a work site",if(arabic)"حدد الموقع لعرض الأبراج والحضور والمهام والتقارير المرتبطة به." else "Choose a site to scope towers, attendance, assignments and reports.")
  Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
   SiteLeadCountCard(if(arabic)"المواقع المسجلة" else "Registered sites",sites.size.toString(),Modifier.weight(1f))
   SiteLeadCountCard(if(arabic)"الموقع النشط" else "Active site",if(activeSiteId==null)(if(arabic)"غير محدد" else "None") else "1",Modifier.weight(1f),MaterialTheme.colorScheme.tertiary)
  }
  SiteLeadSectionCard(if(arabic)"اختر الموقع" else "Select a site",if(arabic)"يظهر الموقع المحدد بإطار مميز." else "The active site is highlighted.") {
   if(sites.isEmpty()) SiteLeadEmptyState(if(arabic)"لا توجد مواقع" else "No sites yet",if(arabic)"أضف موقعك الأول للبدء." else "Add your first site to get started.")
   sites.forEach { site->SiteLeadSelectCard(site.name,site.code,activeSiteId==site.id,arabic){onSelect(site)} }
  }
  SiteLeadSectionCard(if(arabic)"إضافة موقع" else "Add a site",if(arabic)"أدخل اسم الموقع ورمزه." else "Enter the site name and code.") {
   SiteLeadEntryCard(if(arabic)"بيانات الموقع" else "Site details",if(arabic)"اسم الموقع" else "Site name",if(arabic)"رمز الموقع" else "Site code",arabic,onAdd)
  }
 }
}