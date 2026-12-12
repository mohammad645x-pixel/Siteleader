package com.example.sitelead
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.ApartmentEntity
@Composable
internal fun ApartmentSelectionScreen(floorName:String?,apartments:List<ApartmentEntity>,activeApartmentId:String?,arabic:Boolean,onSelect:(ApartmentEntity)->Unit,onAdd:(String)->Unit,feedback:String?) {
 var number by remember{mutableStateOf("")}
 Column(verticalArrangement=Arrangement.spacedBy(14.dp)) {
  SiteLeadPageHeader(if(arabic)"وحدات الطابق" else "FLOOR UNITS",if(arabic)"اختر الشقة" else "Select an apartment",floorName?:if(arabic)"الطابق المحدد" else "Selected floor")
  SiteLeadCountCard(if(arabic)"إجمالي الشقق" else "Total apartments",apartments.size.toString(),Modifier.fillMaxWidth())
  SiteLeadSectionCard(if(arabic)"الشقق المسجلة" else "Apartment directory",if(arabic)"اختر شقة لفتح حزم أعمال HVAC الخاصة بها." else "Select an apartment to open its HVAC work packages.") {
   if(apartments.isEmpty()) SiteLeadEmptyState(if(arabic)"لا توجد شقق" else "No apartments",if(arabic)"أضف رقم الشقة لبدء تسجيل الأعمال." else "Add an apartment number to start tracking work.")
   apartments.forEach{a->SiteLeadSelectCard((if(arabic)"الشقة " else "Apartment ")+a.unitNumber,if(activeApartmentId==a.id)if(arabic)"الشقة النشطة" else "Active apartment" else if(arabic)"فتح الأعمال" else "Open work packages",activeApartmentId==a.id,arabic){onSelect(a)}}
  }
  SiteLeadSectionCard(if(arabic)"إضافة شقة" else "Add apartment") {
   OutlinedTextField(number,{number=it},Modifier.fillMaxWidth(),label={Text(if(arabic)"رقم الشقة" else "Apartment number")},singleLine=true)
   Button(onClick={if(number.isNotBlank()){onAdd(number.trim());number=""}},enabled=number.isNotBlank(),modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(if(arabic)"حفظ الشقة" else "Save apartment")}
  }
  SiteLeadFeedback(feedback)
 }
}