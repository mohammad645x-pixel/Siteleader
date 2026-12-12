package com.example.sitelead
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.TowerEntity
import com.example.sitelead.data.ServiceAreaEntity
@Composable
internal fun TowerServiceAreasScreen(siteName:String?,towers:List<TowerEntity>,serviceAreas:List<ServiceAreaEntity>,activeParentId:String?,arabic:Boolean,onSelectTower:(TowerEntity)->Unit,onSelectServiceArea:(ServiceAreaEntity)->Unit,onAddTower:(String,String)->Unit,onAddServiceArea:(String,String)->Unit,onOpenSummary:()->Unit,feedback:String?) {
 Column(verticalArrangement=Arrangement.spacedBy(18.dp)) {
  SiteLeadPageHeader(if(arabic)"هيكل الموقع" else "SITE STRUCTURE",if(arabic)"الأبراج ومناطق الخدمات" else "Towers & service areas",(if(arabic)"الموقع النشط: " else "Active site: ")+(siteName?:"—"))
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   SiteLeadCountCard(if(arabic)"الأبراج" else "Towers",towers.size.toString(),Modifier.weight(1f))
   SiteLeadCountCard(if(arabic)"مناطق الخدمات" else "Service areas",serviceAreas.size.toString(),Modifier.weight(1f),MaterialTheme.colorScheme.tertiary)
  }
  OutlinedButton(onClick=onOpenSummary,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(if(arabic)"عرض ملخص إنجاز الأبراج" else "View tower progress summary")}
  SiteLeadSectionCard(if(arabic)"الأبراج السكنية" else "Residential towers",if(arabic)"اختر برجاً للانتقال إلى الطوابق." else "Choose a tower to browse its floors.") {
   if(towers.isEmpty()) SiteLeadEmptyState(if(arabic)"لا توجد أبراج" else "No towers",if(arabic)"أضف الأبراج التابعة للموقع الحالي." else "Add towers belonging to this site.")
   towers.forEach{tower->SiteLeadSelectCard(tower.name,tower.code,activeParentId==tower.id,arabic){onSelectTower(tower)}}
   SiteLeadEntryCard(if(arabic)"إضافة برج" else "Add tower",if(arabic)"اسم البرج" else "Tower name",if(arabic)"رمز البرج" else "Tower code",arabic,onAddTower)
  }
  SiteLeadSectionCard(if(arabic)"مناطق الخدمات المشتركة" else "Shared service areas",if(arabic)"مثل غرف المضخات والمبردات والأنفاق." else "For pump rooms, chiller plants and shared service zones.") {
   if(serviceAreas.isEmpty()) SiteLeadEmptyState(if(arabic)"لا توجد مناطق خدمات" else "No service areas",if(arabic)"أضف مناطق الخدمات التي لا تتبع برجاً واحداً." else "Add service zones not tied to a single tower.")
   serviceAreas.forEach{area->SiteLeadSelectCard(area.name,area.code,activeParentId==area.id,arabic){onSelectServiceArea(area)}}
   SiteLeadEntryCard(if(arabic)"إضافة منطقة خدمات" else "Add service area",if(arabic)"اسم المنطقة" else "Area name",if(arabic)"رمز المنطقة" else "Area code",arabic,onAddServiceArea)
  }
  SiteLeadFeedback(feedback)
 }
}