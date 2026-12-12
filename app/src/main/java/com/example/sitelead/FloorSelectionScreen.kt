package com.example.sitelead
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.FloorEntity
@Composable
internal fun FloorSelectionScreen(parentLabel:String?,floors:List<FloorEntity>,activeFloorId:String?,arabic:Boolean,onSelect:(FloorEntity)->Unit,onAdd:(String,String)->Unit,feedback:String?) {
 var custom by remember{mutableStateOf("")}
 Column(verticalArrangement=Arrangement.spacedBy(14.dp)) {
  SiteLeadPageHeader(if(arabic)"مستويات المبنى" else "BUILDING LEVELS",if(arabic)"اختر الطابق" else "Select a floor",parentLabel?:if(arabic)"النطاق المحدد" else "Selected scope")
  SiteLeadSectionCard(if(arabic)"الطوابق المتاحة" else "Available floors",(if(arabic)"عدد المستويات: " else "Levels: ")+floors.size) {
   if(floors.isEmpty()) SiteLeadEmptyState(if(arabic)"لا توجد طوابق" else "No floors",if(arabic)"أضف الطوابق أو الأقبية أو السطح." else "Add floors, basements or the roof level.")
   floors.forEach{floor->SiteLeadSelectCard(floor.displayName,floor.floorCode,activeFloorId==floor.id,arabic){onSelect(floor)}}
  }
  SiteLeadSectionCard(if(arabic)"إضافة طابق" else "Add a floor",if(arabic)"اختر مستوى شائعاً أو أدخل رمزاً مخصصاً." else "Choose a common level or enter a custom code.") {
   SiteLeadQuickChips(listOf("GF","P1","F1","F2","B1","RF")){code->
    val label=when(code){"GF"->if(arabic)"الطابق الأرضي" else "Ground Floor";"P1"->if(arabic)"بوديوم 1" else "Podium 1";"RF"->if(arabic)"السطح" else "Roof";else->(if(arabic)"الطابق " else "Floor ")+code}
    onAdd(code,label)
   }
   OutlinedTextField(custom,{custom=it},Modifier.fillMaxWidth(),label={Text(if(arabic)"رمز الطابق المخصص" else "Custom floor code")},singleLine=true)
   Button(onClick={if(custom.isNotBlank()){val value=custom.trim();onAdd(value,(if(arabic)"الطابق " else "Floor ")+value);custom=""}},enabled=custom.isNotBlank(),modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(if(arabic)"إضافة الطابق" else "Add floor")}
  }
  SiteLeadFeedback(feedback)
 }
}