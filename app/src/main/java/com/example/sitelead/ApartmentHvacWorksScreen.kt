package com.example.sitelead
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.HvacWorkTaskEntity
import com.example.sitelead.data.HvacTaskStatus
@Composable
internal fun ApartmentHvacWorksScreen(apartmentLabel:String?,apartmentSelected:Boolean,tasks:List<HvacWorkTaskEntity>,arabic:Boolean,feedback:String?,onAddTask:(String)->Unit,onAdvance:(HvacWorkTaskEntity)->Unit) {
 var custom by remember{mutableStateOf("")}
 val presets=listOf("FCU" to "FCU","Chilled Water Piping" to "تمديدات المياه المبردة","Valve Package" to "مجموعة الصمامات","Testing" to "الاختبارات")
 val completed=tasks.count{it.status==HvacTaskStatus.COMPLETED}
 val active=tasks.count{it.status==HvacTaskStatus.IN_PROGRESS}
 Column(verticalArrangement=Arrangement.spacedBy(18.dp)) {
  SiteLeadPageHeader(if(arabic)"تنفيذ الأعمال" else "FIELD WORK",if(arabic)"أعمال التكييف داخل الشقة" else "Apartment HVAC works",(if(arabic)"الشقة النشطة: " else "Active apartment: ")+(apartmentLabel?:"—"))
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
   SiteLeadCountCard(if(arabic)"إجمالي الأعمال" else "Total tasks",tasks.size.toString(),Modifier.weight(1f))
   SiteLeadCountCard(if(arabic)"قيد التنفيذ" else "In progress",active.toString(),Modifier.weight(1f),MaterialTheme.colorScheme.tertiary)
   SiteLeadCountCard(if(arabic)"مكتملة" else "Completed",completed.toString(),Modifier.weight(1f))
  }
  if(!apartmentSelected) SiteLeadEmptyState(if(arabic)"لم يتم اختيار شقة" else "No apartment selected",if(arabic)"اختر شقة أولاً لإضافة الأعمال." else "Select an apartment before adding work.")
  SiteLeadSectionCard(if(arabic)"إضافة حزمة عمل" else "Add a work package",if(arabic)"اختر نوع العمل أو أدخل اسماً مخصصاً." else "Choose a work type or enter a custom package.") {
   SiteLeadQuickChips(presets.map{if(arabic)it.second else it.first}){selected->if(apartmentSelected)onAddTask(presets.firstOrNull{it.first==selected||it.second==selected}?.first?:selected)}
   OutlinedTextField(custom,{custom=it},Modifier.fillMaxWidth(),label={Text(if(arabic)"اسم عمل مخصص" else "Custom work package")},singleLine=true)
   Button(onClick={if(custom.isNotBlank()&&apartmentSelected){onAddTask(custom.trim());custom=""}},enabled=custom.isNotBlank()&&apartmentSelected,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)){Text(if(arabic)"إضافة حزمة العمل" else "Add work package")}
  }
  SiteLeadFeedback(feedback)
  SiteLeadSectionCard(if(arabic)"قائمة الأعمال" else "Work package tracker",if(arabic)"تتحدث الحالات من سجلات Room المحفوظة." else "Statuses are read from persisted Room records.") {
   if(tasks.isEmpty()) SiteLeadEmptyState(if(arabic)"لا توجد أعمال" else "No work packages",if(arabic)"أضف أول حزمة عمل لهذه الشقة." else "Add the first work package for this apartment.")
   tasks.forEach{TaskRow(it,arabic){onAdvance(it)}}
  }
 }
}