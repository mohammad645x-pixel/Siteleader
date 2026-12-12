package com.example.sitelead
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.TowerSummaryRow
import com.example.sitelead.ui.theme.SiteLeadNumberFont
@Composable
internal fun TowerSummaryScreen(summaries:List<TowerSummaryRow>,siteName:String?,arabic:Boolean) {
 Column(verticalArrangement=Arrangement.spacedBy(18.dp)) {
  SiteLeadPageHeader(if(arabic)"أداء المشروع" else "PROJECT PERFORMANCE",if(arabic)"ملخص الأبراج" else "Tower progress",siteName?:if(arabic)"الموقع النشط" else "Active site")
  SiteLeadCountCard(if(arabic)"عدد الأبراج" else "Tower count",summaries.size.toString(),Modifier.fillMaxWidth())
  if(summaries.isEmpty()) SiteLeadEmptyState(if(arabic)"لا توجد بيانات" else "No tower data",if(arabic)"أضف الأبراج والمهام لعرض مؤشرات الإنجاز." else "Add towers and tasks to see progress metrics.")
  else summaries.forEach{tower->
   val progress=if(tower.taskCount==0)0f else tower.completedTaskCount.toFloat()/tower.taskCount
   SiteLeadSectionCard(tower.name,tower.code){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
     Text(if(arabic)"إنجاز المهام" else "Task completion",color=MaterialTheme.colorScheme.onSurfaceVariant)
     Text(tower.completedTaskCount.toString()+"/"+tower.taskCount,style=MaterialTheme.typography.titleLarge.copy(fontFamily=SiteLeadNumberFont),color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
    }
    LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth().height(9.dp))
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
     SiteLeadCountCard(if(arabic)"الطوابق" else "Floors",tower.floorCount.toString(),Modifier.weight(1f))
     SiteLeadCountCard(if(arabic)"الشقق" else "Apartments",tower.apartmentCount.toString(),Modifier.weight(1f))
     SiteLeadCountCard(if(arabic)"متوقفة" else "On hold",tower.onHoldTaskCount.toString(),Modifier.weight(1f),MaterialTheme.colorScheme.error)
    }
   }
  }
  SiteLeadSectionCard(if(arabic)"مصدر البيانات" else "Data source"){
   Text(if(arabic)"جميع المؤشرات محسوبة مباشرة من سجلات Room للموقع النشط. تصدير Excel غير متاح في هذه النسخة." else "All metrics are calculated from live Room records for the active site. Excel export is not available in this build.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
  }
 }
}